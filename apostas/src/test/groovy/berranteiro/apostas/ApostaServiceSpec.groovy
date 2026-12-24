package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException
import berranteiro.apostas.odds.CalculadoraPremios
import berranteiro.apostas.odds.Odd
import grails.test.hibernate.HibernateSpec
import grails.testing.services.ServiceUnitTest

import java.time.Instant

class ApostaServiceSpec extends HibernateSpec implements ServiceUnitTest<ApostaService> {

    LiquidacaoService liquidacao
    Long usuarioId

    List<Class> getDomainClasses() {
        return [Usuario, Carteira, Lancamento, TabelaOdds, LinhaOdds, Banca, CavaloBanca, Aposta, Notificacao]
    }

    void setup() {
        service.cotacaoService = Stub(CotacaoService) {
            paraReais(_, _) >> { BigDecimal valor, Moeda moeda -> ValorMonetario.emReais(valor) }
        }
        service.carteiraService = new CarteiraService(cotacaoService: service.cotacaoService)
        service.bancaService = new BancaService()
        liquidacao = new LiquidacaoService(bancaService: service.bancaService, carteiraService: service.carteiraService)
        Fabrica.gravarTabela()
        service.bancaService.abrir(Fabrica.eventoCriada())
        Usuario usuario = new Usuario(nome: 'Ana', email: 'ana@teste.com', senhaHash: 'x').save(failOnError: true)
        new Carteira(usuario: usuario, saldo: 100).save(failOnError: true, flush: true)
        usuarioId = usuario.id
    }

    void 'odd 5-1 paga #premio em #tipo para dez reais'() {
        expect:
        CalculadoraPremios.premio(10.0, CalculadoraPremios.retorno(tipo, new Odd(5, 1, 12.00))) == premio

        where:
        tipo             | premio
        TipoAposta.WIN   | 60
        TipoAposta.PLACE | 35
        TipoAposta.SHOW  | 22.5
    }

    void '#tipo com chegada em #posicao: acerto #acerto'() {
        given:
        List<Integer> ordem = [1, 2, 4, 5, 6]
        ordem.add(posicao - 1, 3)

        expect:
        CalculadoraPremios.acertou(tipo, [3], false, ordem) == acerto

        where:
        tipo             | posicao | acerto
        TipoAposta.WIN   | 1       | true
        TipoAposta.WIN   | 2       | false
        TipoAposta.PLACE | 2       | true
        TipoAposta.PLACE | 3       | false
        TipoAposta.SHOW  | 3       | true
        TipoAposta.SHOW  | 4       | false
    }

    void 'debita a carteira, soma na banca e lista a corrida'() {
        when:
        Map aposta = apostar(3, 40.0)
        limparSessao()

        then:
        aposta.estado == 'PENDENTE'
        saldo() == 60
        service.bancaService.consultar(1).total == 10_040
        service.listarCorridas(usuarioId) == [1]
        service.listar(usuarioId)*.cavalos*.nome == [['Cavalo 3']]
    }

    void 'recusa saldo insuficiente, cavalo inexistente e corrida já iniciada'() {
        given:
        if (fechada) {
            liquidacao.fechar(1, Instant.now())
        }

        when:
        apostar(numero, valor)

        then:
        NegocioException e = thrown()
        e.codigo == codigo
        saldo() == 100

        where:
        numero | valor | fechada | codigo
        3      | 100.1 | false   | 'SALDO_INSUFICIENTE'
        9      | 10.0  | false   | 'DADOS_INVALIDOS'
        3      | 10.0  | true    | 'APOSTAS_ENCERRADAS'
    }

    void 'paga uma única vez pela odd final e notifica só quem ganhou'() {
        given:
        apostar(3, 10.0)
        apostar(1, 10.0)
        limparSessao()

        when:
        liquidacao.fechar(1, Instant.now())
        limparSessao()
        2.times {
            liquidacao.pagar(1, [3, 1, 2, 4, 5, 6])
            limparSessao()
        }

        then:
        service.listar(usuarioId)*.estado == ['PERDIDA', 'GANHA']
        service.listar(usuarioId)*.premio == [0, 60]
        saldo() == 140
        service.carteiraService.extrato(usuarioId)*.tipo == ['PREMIO', 'APOSTA', 'APOSTA']
        Notificacao.list()*.valor == [60]
        service.bancaService.consultar(1).estado == 'PAGA'
    }

    void 'estorna aposta feita depois da largada e a tira da banca'() {
        given:
        apostar(3, 50.0)
        limparSessao()

        when:
        liquidacao.fechar(1, Instant.now().minusSeconds(5))
        limparSessao()

        then:
        service.listar(usuarioId)*.estado == ['ESTORNADA']
        saldo() == 100
        service.bancaService.consultar(1).total == 10_000
        Notificacao.count() == 1

        when:
        new NotificacaoService().marcarLidas(usuarioId)
        limparSessao()

        then:
        Notificacao.list()*.lida == [true]
    }

    void 'Exacta Box cobra cada combinação, não mexe na banca e paga a vencedora'() {
        given:
        Map aposta = service.registrar(usuarioId, 1, new DadosAposta([
                tipo: 'EXACTA', selecao: [1, 2, 3], box: true, valor: 2, moeda: 'BRL',
        ]))
        Map estimativa = service.estimar(1, new SelecaoAposta('EXACTA', [3, 1], false))
        limparSessao()

        when:
        liquidacao.fechar(1, Instant.now())
        limparSessao()
        liquidacao.pagar(1, [3, 1, 2, 4, 5, 6])
        limparSessao()
        Map paga = service.listar(usuarioId).first()

        then:
        aposta.combinacoes == 6
        aposta.custo == 12
        service.bancaService.consultar(1).total == 10_000
        paga.estado == 'GANHA'
        paga.premio == CalculadoraPremios.premio(2.0, estimativa.retornoMinimo)
        saldo() == 100 - 12 + paga.premio
        Notificacao.first().mensagem.contains('Exacta Box')
    }

    void 'não paga antes de fechar a banca'() {
        when:
        liquidacao.pagar(1, [1, 2, 3, 4, 5, 6])

        then:
        thrown(IllegalStateException)
    }

    private Map apostar(int numero, BigDecimal valor) {
        return service.registrar(usuarioId, 1, new DadosAposta([tipo: 'WIN', selecao: [numero], valor: valor, moeda: 'BRL']))
    }

    private BigDecimal saldo() {
        return service.carteiraService.consultar(usuarioId).saldo
    }

    private static void limparSessao() {
        Aposta.withSession { it.flush(); it.clear() }
    }
}

package berranteiro.apostas

import berranteiro.apostas.cotacao.ClienteCotacao
import berranteiro.apostas.erro.NegocioException
import grails.test.hibernate.HibernateSpec
import grails.testing.services.ServiceUnitTest

class CarteiraServiceSpec extends HibernateSpec implements ServiceUnitTest<CarteiraService> {

    Long usuarioId

    List<Class> getDomainClasses() {
        return [Usuario, Carteira, Lancamento]
    }

    void setup() {
        ClienteCotacao cliente = Stub { buscar() >> [(Moeda.USD): 5.0, (Moeda.EUR): 6.0] }
        service.cotacaoService = new CotacaoService(clienteCotacao: cliente)
        Usuario usuario = new Usuario(nome: 'Ana', email: 'ana@teste.com', senhaHash: 'x').save(failOnError: true)
        new Carteira(usuario: usuario).save(failOnError: true, flush: true)
        usuarioId = usuario.id
    }

    void 'deposita convertendo para reais e registra a cotação'() {
        when:
        Map lancamento = service.depositar(usuarioId, 10.0, Moeda.USD)

        then:
        lancamento.valor == 50
        lancamento.valorOriginal == 10
        lancamento.cotacao == 5
        lancamento.moeda == 'USD'
        service.consultar(usuarioId).saldo == 50
    }

    void 'debita até o saldo e recusa além dele'() {
        given:
        service.depositar(usuarioId, 30.0, Moeda.BRL)
        service.debitar(usuarioId, TipoLancamento.APOSTA, 'Aposta', ValorMonetario.emReais(30.0))

        when:
        service.debitar(usuarioId, TipoLancamento.APOSTA, 'Aposta', ValorMonetario.emReais(0.01))

        then:
        NegocioException e = thrown()
        e.codigo == 'SALDO_INSUFICIENTE'
        service.consultar(usuarioId).saldo == 0
        service.extrato(usuarioId)*.valor == [-30, 30]
        service.extrato(usuarioId)*.saldoApos == [0, 30]
    }

    void 'recusa o valor #valor'() {
        when:
        ValorMonetario.ler(valor)

        then:
        NegocioException e = thrown()
        e.status == 400

        where:
        valor << [null, '10', 0, -1, 1.001, 100_001]
    }
}

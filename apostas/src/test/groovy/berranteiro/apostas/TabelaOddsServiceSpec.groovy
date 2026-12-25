package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException
import grails.test.hibernate.HibernateSpec
import grails.testing.services.ServiceUnitTest

class TabelaOddsServiceSpec extends HibernateSpec implements ServiceUnitTest<TabelaOddsService> {

    static final Map GENEROSA = [nome: 'Generosa', linhas: [
            [numerador: 1, denominador: 1, premio: 9.5], [numerador: 5, denominador: 1, premio: 30],
    ]]

    List<Class> getDomainClasses() {
        return [TabelaOdds, LinhaOdds, Banca, CavaloBanca]
    }

    void setup() {
        service.bancaService = new BancaService()
        Fabrica.gravarTabela()
        service.bancaService.abrir(Fabrica.eventoCriada())
        limparSessao()
    }

    void 'cria, altera e associa uma tabela, mudando os prêmios só da corrida escolhida'() {
        given:
        service.bancaService.abrir(Fabrica.eventoCriada(2))
        Long id = service.criar(new DadosTabela(GENEROSA)).id
        limparSessao()

        when:
        service.associar(1, id)
        limparSessao()

        then:
        service.bancaService.consultar(1).cavalos[0].premio == 9.5
        service.bancaService.consultar(2).cavalos[0].premio == 4

        when:
        service.alterar(id, new DadosTabela([nome: 'Outra', linhas: [[numerador: 1, denominador: 1, premio: 7]]]))
        limparSessao()

        then:
        service.listar()*.nome == ['Padrão', 'Outra']
        LinhaOdds.countByTabela(TabelaOdds.get(id)) == 1
        service.bancaService.consultar(1).cavalos*.premio.toUnique() == [7]
    }

    void 'recusa nome repetido, tabela inexistente e corrida iniciada'() {
        given:
        Banca.findByCorridaId(1).estado = EstadoBanca.PAGA

        when:
        acao.call(service)

        then:
        NegocioException e = thrown()
        e.status == status

        where:
        status | acao
        409    | { it.criar(new DadosTabela(GENEROSA + [nome: 'Padrão'])) }
        404    | { it.alterar(99, new DadosTabela(GENEROSA)) }
        409    | { it.associar(1, 1) }
    }

    void 'recusa #dados'() {
        when:
        new DadosTabela(GENEROSA + dados)

        then:
        NegocioException e = thrown()
        e.status == 400

        where:
        dados << [
                [nome: ''], [linhas: []], [linhas: 'x'], [linhas: [[numerador: 0, denominador: 1, premio: 3]]],
                [linhas: [[numerador: 1, denominador: 1, premio: 2]]], [linhas: [[numerador: 1, denominador: 1]]],
                [linhas: [[numerador: 1, denominador: 1, premio: 4], [numerador: 2, denominador: 2, premio: 5]]],
        ]
    }

    private static void limparSessao() {
        Banca.withSession { it.flush(); it.clear() }
    }
}

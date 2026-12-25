package berranteiro.corridas

import berranteiro.corridas.erro.NegocioException
import spock.lang.Specification

class DadosCorridaSpec extends Specification {

    void 'recusa #extras'() {
        when:
        new DadosCorrida(Fabrica.corpoCorrida(extras))

        then:
        NegocioException e = thrown()
        e.status == 400

        where:
        extras << [
                [nome: ' '], [local: null], [distancia: 100], [distancia: '1600'], [largadaPrevista: '2020-01-01T10:00:00Z'],
                [largadaPrevista: 'amanhã'], [largadaPrevista: null], [quantidade: 5], [quantidade: 11], [quantidade: 'oito'],
                [cavaloIds: [1, 2]], [cavaloIds: [1, 1, 2, 3, 4, 5]], [cavaloIds: 'todos'],
        ]
    }

    void 'usa oito cavalos por padrão'() {
        expect:
        new DadosCorrida(Fabrica.corpoCorrida()).quantidade == 8
    }
}

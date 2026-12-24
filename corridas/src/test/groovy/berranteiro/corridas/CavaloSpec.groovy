package berranteiro.corridas

import berranteiro.corridas.importacao.ClienteWikidata
import berranteiro.corridas.importacao.GeradorEstatisticas
import spock.lang.Specification

class CavaloSpec extends Specification {

    void 'calcula derrotas e média das últimas posições'() {
        given:
        Cavalo cavalo = new Cavalo(corridas: 10, vitorias: 3, ultimasPosicoes: '1,2,4')

        expect:
        cavalo.derrotas == 7
        cavalo.mediaPosicoes == 2.3
    }

    void 'registra o resultado e guarda só as cinco últimas posições'() {
        given:
        Cavalo cavalo = new Cavalo(corridas: 10, vitorias: 3, ultimasPosicoes: '2,3,4,5,6')

        when:
        cavalo.registrarResultado(1)

        then:
        cavalo.corridas == 11
        cavalo.vitorias == 4
        cavalo.ultimasPosicoes == '1,2,3,4,5'
    }

    void 'gera estatísticas coerentes'() {
        given:
        GeradorEstatisticas gerador = new GeradorEstatisticas(new Random(7))

        expect:
        (1..200).every {
            Map dados = gerador.gerar()
            dados.vitorias <= dados.corridas && dados.ultimasPosicoes.split(',')*.toInteger().every { it in 1..10 }
        }
    }

    void 'converte a resposta do Wikidata'() {
        given:
        String json = '{"results":{"bindings":[{"item":{"value":"http://www.wikidata.org/entity/Q9"},"nome":{"value":"Trovão"}}]}}'

        expect:
        ClienteWikidata.converter(json) == [[item: 'Q9', nome: 'Trovão']]
    }
}

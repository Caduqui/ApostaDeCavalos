package berranteiro.corridas

import berranteiro.corridas.importacao.ClienteWikidata
import berranteiro.corridas.importacao.GeradorEstatisticas
import grails.testing.gorm.DataTest
import grails.testing.services.ServiceUnitTest
import spock.lang.Specification

class ImportacaoServiceSpec extends Specification implements ServiceUnitTest<ImportacaoService>, DataTest {

    ClienteWikidata cliente = Mock()

    void setup() {
        mockDomains(Cavalo, Jockey)
        service.clienteWikidata = cliente
        service.geradorEstatisticas = new GeradorEstatisticas(new Random(1))
    }

    void 'grava os cavalos do Wikidata sem repetir'() {
        given:
        List<Map> registros = (1..12).collect { [item: "Q${it}", nome: "Cavalo ${it}", sexo: 'Q43445', nascimento: '2020-05-01T00:00:00Z'] }
        cliente.buscarCavalos() >> registros + [registros.first()]

        when:
        service.importarCavalos()

        then:
        Cavalo.count() == 12
        Cavalo.findByNome('Cavalo 1').sexo == Sexo.FEMEA
    }

    void 'usa a lista de reserva se o Wikidata falhar ou trouxer pouco'() {
        given:
        cliente.buscarCavalos() >> { throw new IOException('fora do ar') }
        cliente.buscarJockeys() >> []

        when:
        service.importarCavalos()
        service.importarJockeys()

        then:
        Cavalo.count() == 20
        Jockey.count() == 12
    }

    void 'não importa de novo se já houver cavalos'() {
        given:
        new Cavalo(codigoExterno: 'Q1', nome: 'A', sexo: Sexo.MACHO, nascimento: '2020-01-01', ultimasPosicoes: '1').save(validate: false)

        when:
        service.importarCavalos()

        then:
        0 * cliente.buscarCavalos()
    }
}

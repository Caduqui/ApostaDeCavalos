package berranteiro.corridas

import berranteiro.corridas.importacao.ClienteWikidata
import berranteiro.corridas.importacao.GeradorEstatisticas
import com.fasterxml.jackson.databind.ObjectMapper
import grails.gorm.transactions.Transactional
import groovy.util.logging.Slf4j

import java.time.LocalDate

@Slf4j
class ImportacaoService {

    static final int MINIMO_REGISTROS = 10

    private static final Map<String, Sexo> SEXOS = [Q43445: Sexo.FEMEA, Q6581072: Sexo.FEMEA]

    ClienteWikidata clienteWikidata
    GeradorEstatisticas geradorEstatisticas

    @Transactional
    void importarCavalos() {
        if (Cavalo.count()) {
            return
        }
        buscar('cavalos') { clienteWikidata.buscarCavalos() }.each { Map<String, String> dados ->
            new Cavalo([
                    codigoExterno: dados.item,
                    nome         : dados.nome,
                    sexo         : SEXOS.getOrDefault(dados.sexo, Sexo.MACHO),
                    nascimento   : converterData(dados.nascimento),
            ] + geradorEstatisticas.gerar()).save(failOnError: true)
        }
    }

    @Transactional
    void importarJockeys() {
        if (Jockey.count()) {
            return
        }
        buscar('jockeys') { clienteWikidata.buscarJockeys() }.each { Map<String, String> dados ->
            Map<String, Object> estatisticas = geradorEstatisticas.gerar()
            new Jockey(
                    codigoExterno: dados.item,
                    nome: dados.nome,
                    pais: dados.pais,
                    nascimento: converterData(dados.nascimento),
                    corridas: estatisticas.corridas as int,
                    vitorias: estatisticas.vitorias as int,
            ).save(failOnError: true)
        }
    }

    private List<Map<String, String>> buscar(String tipo, Closure<List<Map<String, String>>> consulta) {
        try {
            List<Map<String, String>> registros = consulta.call().unique { Map<String, String> dados -> dados.item }
            if (registros.size() >= MINIMO_REGISTROS) {
                return registros
            }
            log.warn('Wikidata trouxe poucos {}; usando a lista de reserva', tipo)
        } catch (IOException e) {
            log.warn('Wikidata indisponível para {}; usando a lista de reserva: {}', tipo, e.message)
        }
        return lerReserva(tipo)
    }

    private List<Map<String, String>> lerReserva(String tipo) {
        return getClass().getResourceAsStream("/reserva/${tipo}.json").withCloseable { InputStream arquivo ->
            new ObjectMapper().readValue(arquivo, List)
        }
    }

    private static LocalDate converterData(String data) {
        return LocalDate.parse(data.take(10))
    }
}

package berranteiro.corridas.importacao

import com.fasterxml.jackson.databind.ObjectMapper
import groovy.transform.CompileStatic

import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets
import java.time.Duration
import java.time.LocalDate

@CompileStatic
class ClienteWikidata {

    static final int ANO_MINIMO_CAVALO = 2016
    static final int IDADE_MINIMA_CAVALO = 2
    static final int ANO_MINIMO_JOCKEY = 1980
    static final int LIMITE = 60

    private static final Duration TEMPO_LIMITE = Duration.ofSeconds(30)

    private final String url
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build()

    ClienteWikidata(String url) {
        this.url = url
    }

    List<Map<String, String>> buscarCavalos() {
        int anoMaximo = LocalDate.now().year - IDADE_MINIMA_CAVALO
        return consultar("""
            SELECT ?item ?nome ?sexo ?nascimento WHERE {
              ?item wdt:P31 wd:Q726; wdt:P21 ?sexo; wdt:P569 ?nascimento; rdfs:label ?nome.
              FILTER(LANG(?nome) = "en" && YEAR(?nascimento) >= ${ANO_MINIMO_CAVALO} && YEAR(?nascimento) <= ${anoMaximo})
              FILTER NOT EXISTS { ?item wdt:P570 ?morte }
            } LIMIT ${LIMITE}""")
    }

    List<Map<String, String>> buscarJockeys() {
        return consultar("""
            SELECT ?item ?nome ?pais ?nascimento WHERE {
              ?item wdt:P106 wd:Q466640; wdt:P569 ?nascimento; rdfs:label ?nome.
              OPTIONAL { ?item wdt:P27 ?origem. ?origem rdfs:label ?pais. FILTER(LANG(?pais) = "pt") }
              FILTER(LANG(?nome) = "en" && YEAR(?nascimento) >= ${ANO_MINIMO_JOCKEY})
              FILTER(!(YEAR(?nascimento) = 2000 && MONTH(?nascimento) = 1 && DAY(?nascimento) = 1))
              FILTER NOT EXISTS { ?item wdt:P570 ?morte }
            } LIMIT ${LIMITE}""")
    }

    private List<Map<String, String>> consultar(String consulta) {
        String parametros = 'format=json&query=' + URLEncoder.encode(consulta, StandardCharsets.UTF_8)
        HttpRequest requisicao = HttpRequest.newBuilder(URI.create("${url}?${parametros}"))
                .timeout(TEMPO_LIMITE)
                .header('User-Agent', 'ApostaDeCavalos/1.0')
                .build()
        HttpResponse<String> resposta = http.send(requisicao, HttpResponse.BodyHandlers.ofString())
        if (resposta.statusCode() != 200) {
            throw new IOException("Wikidata respondeu ${resposta.statusCode()}")
        }
        return converter(resposta.body())
    }

    static List<Map<String, String>> converter(String json) {
        Map corpo = new ObjectMapper().readValue(json, Map)
        List<Map<String, Map>> linhas = (corpo.results as Map).bindings as List<Map<String, Map>>
        return linhas.collect { Map<String, Map> linha ->
            linha.collectEntries { String campo, Map valor -> [campo, valor.value.toString().tokenize('/').last()] } as Map<String, String>
        }
    }
}

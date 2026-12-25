package berranteiro.apostas.cotacao

import berranteiro.apostas.Moeda
import com.fasterxml.jackson.databind.ObjectMapper
import groovy.transform.CompileStatic

import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

@CompileStatic
class ClienteCotacao {

    private static final Duration TEMPO_LIMITE = Duration.ofSeconds(5)

    private final String url
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(TEMPO_LIMITE).build()

    ClienteCotacao(String url) {
        this.url = url
    }

    Map<Moeda, BigDecimal> buscar() {
        HttpRequest requisicao = HttpRequest.newBuilder(URI.create("${url}/USD-BRL,EUR-BRL")).timeout(TEMPO_LIMITE).build()
        HttpResponse<String> resposta = http.send(requisicao, HttpResponse.BodyHandlers.ofString())
        if (resposta.statusCode() != 200) {
            throw new IOException("O serviço de cotação respondeu ${resposta.statusCode()}")
        }
        return converter(resposta.body())
    }

    static Map<Moeda, BigDecimal> converter(String json) {
        Map<String, Map> corpo = new ObjectMapper().readValue(json, Map) as Map<String, Map>
        return [
                (Moeda.USD): new BigDecimal(corpo.USDBRL.bid.toString()),
                (Moeda.EUR): new BigDecimal(corpo.EURBRL.bid.toString()),
        ]
    }
}

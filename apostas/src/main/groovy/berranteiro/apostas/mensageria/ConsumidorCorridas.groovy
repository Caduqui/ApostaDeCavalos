package berranteiro.apostas.mensageria

import berranteiro.apostas.BancaService
import berranteiro.apostas.LiquidacaoService
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import groovy.transform.CompileStatic
import org.springframework.kafka.annotation.KafkaListener

import java.time.Instant

@CompileStatic
class ConsumidorCorridas {

    BancaService bancaService
    LiquidacaoService liquidacaoService

    private final ObjectMapper json = new ObjectMapper().enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)

    @KafkaListener(topics = 'corridas.criada')
    void criada(String mensagem) {
        bancaService.abrir(ler(mensagem))
    }

    @KafkaListener(topics = 'corridas.iniciada')
    void iniciada(String mensagem) {
        Map<String, Object> evento = ler(mensagem)
        liquidacaoService.fechar(evento.corridaId as Long, Instant.parse(evento.iniciadaEm as String))
    }

    @KafkaListener(topics = 'corridas.finalizada')
    void finalizada(String mensagem) {
        Map<String, Object> evento = ler(mensagem)
        liquidacaoService.pagar(evento.corridaId as Long, evento.ordemChegada as List<Integer>)
    }

    private Map<String, Object> ler(String mensagem) {
        return json.readValue(mensagem, Map) as Map<String, Object>
    }
}

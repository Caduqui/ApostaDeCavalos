package berranteiro.agendador.mensageria

import berranteiro.agendador.AgendamentoService
import com.fasterxml.jackson.databind.ObjectMapper
import groovy.transform.CompileStatic
import org.springframework.kafka.annotation.KafkaListener

import java.time.Instant

@CompileStatic
class ConsumidorCorridas {

    AgendamentoService agendamentoService

    private final ObjectMapper json = new ObjectMapper()

    @KafkaListener(topics = 'corridas.criada')
    void criada(String mensagem) {
        Map<String, Object> evento = ler(mensagem)
        agendamentoService.agendar(evento.corridaId as Long, evento.nome as String, Instant.parse(evento.largadaPrevista as String))
    }

    @KafkaListener(topics = 'corridas.iniciada')
    void iniciada(String mensagem) {
        agendamentoService.cancelar(ler(mensagem).corridaId as Long)
    }

    private Map<String, Object> ler(String mensagem) {
        return json.readValue(mensagem, Map) as Map<String, Object>
    }
}

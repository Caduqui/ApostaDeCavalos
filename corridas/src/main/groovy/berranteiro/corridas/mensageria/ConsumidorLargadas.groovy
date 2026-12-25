package berranteiro.corridas.mensageria

import berranteiro.corridas.CorridaService
import berranteiro.corridas.erro.NegocioException
import com.fasterxml.jackson.databind.ObjectMapper
import groovy.transform.CompileStatic
import groovy.util.logging.Slf4j
import org.springframework.kafka.annotation.KafkaListener

@Slf4j
@CompileStatic
class ConsumidorLargadas {

    CorridaService corridaService

    private final ObjectMapper json = new ObjectMapper()

    @KafkaListener(topics = 'corridas.largada-solicitada')
    void solicitada(String mensagem) {
        Long corridaId = json.readValue(mensagem, Map).corridaId as Long
        try {
            corridaService.largar(corridaId)
        } catch (NegocioException e) {
            log.info('Largada automática da corrida {} ignorada: {}', corridaId, e.message)
        }
    }
}

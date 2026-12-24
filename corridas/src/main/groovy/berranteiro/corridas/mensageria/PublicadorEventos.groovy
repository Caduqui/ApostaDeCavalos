package berranteiro.corridas.mensageria

import com.fasterxml.jackson.databind.ObjectMapper
import groovy.transform.CompileStatic
import groovy.util.logging.Slf4j
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.transaction.support.TransactionSynchronization
import org.springframework.transaction.support.TransactionSynchronizationManager

@Slf4j
@CompileStatic
class PublicadorEventos {

    static final String CRIADA = 'corridas.criada'
    static final String INICIADA = 'corridas.iniciada'
    static final String FINALIZADA = 'corridas.finalizada'

    private final KafkaTemplate<String, String> kafka
    private final ObjectMapper json = new ObjectMapper()

    PublicadorEventos(KafkaTemplate<String, String> kafka) {
        this.kafka = kafka
    }

    void publicar(String topico, Long corridaId, Map<String, Object> dados) {
        String mensagem = json.writeValueAsString(dados)
        if (!TransactionSynchronizationManager.synchronizationActive) {
            enviar(topico, corridaId, mensagem)
            return
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            void afterCommit() {
                enviar(topico, corridaId, mensagem)
            }
        })
    }

    private void enviar(String topico, Long corridaId, String mensagem) {
        try {
            kafka.send(topico, corridaId.toString(), mensagem).addCallback({ }, { Throwable e -> registrarFalha(topico, corridaId, e) })
        } catch (RuntimeException e) {
            registrarFalha(topico, corridaId, e)
        }
    }

    private static void registrarFalha(String topico, Long corridaId, Throwable e) {
        log.error('Falha ao publicar {} da corrida {}', topico, corridaId, e)
    }
}

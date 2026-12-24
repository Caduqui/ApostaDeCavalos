package berranteiro.agendador.mensageria

import groovy.json.JsonOutput
import groovy.transform.CompileStatic
import org.springframework.kafka.core.KafkaTemplate

import java.util.concurrent.TimeUnit

@CompileStatic
class PublicadorLargadas {

    static final String TOPICO = 'corridas.largada-solicitada'

    private static final long TEMPO_LIMITE_S = 10

    private final KafkaTemplate<String, String> kafka

    PublicadorLargadas(KafkaTemplate<String, String> kafka) {
        this.kafka = kafka
    }

    void solicitar(Long corridaId) {
        kafka.send(TOPICO, corridaId.toString(), JsonOutput.toJson([corridaId: corridaId])).get(TEMPO_LIMITE_S, TimeUnit.SECONDS)
    }
}

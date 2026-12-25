package spring

import berranteiro.agendador.Relogio
import berranteiro.agendador.mensageria.ConsumidorCorridas
import berranteiro.agendador.mensageria.PublicadorLargadas
import org.springframework.kafka.listener.DefaultErrorHandler
import org.springframework.util.backoff.FixedBackOff

beans = {
    tratadorFalhasKafka(DefaultErrorHandler, new FixedBackOff(1000, 60))
    publicadorLargadas(PublicadorLargadas, ref('kafkaTemplate'))
    consumidorCorridas(ConsumidorCorridas) {
        agendamentoService = ref('agendamentoService')
    }
    relogio(Relogio) { bean ->
        agendamentoService = ref('agendamentoService')
        bean.destroyMethod = 'parar'
    }
}

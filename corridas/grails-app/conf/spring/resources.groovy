package spring

import berranteiro.corridas.importacao.ClienteWikidata
import berranteiro.corridas.importacao.GeradorEstatisticas
import berranteiro.corridas.mensageria.ConsumidorLargadas
import berranteiro.corridas.mensageria.PublicadorEventos
import berranteiro.corridas.seguranca.ValidadorToken
import berranteiro.corridas.simulacao.MotorCorridas
import berranteiro.corridas.simulacao.SorteioChegada
import berranteiro.corridas.simulacao.TransmissorCorridas
import org.springframework.kafka.listener.DefaultErrorHandler
import org.springframework.util.backoff.FixedBackOff

import java.security.SecureRandom

beans = {
    clienteWikidata(ClienteWikidata, '${wikidata.url}')
    geradorEstatisticas(GeradorEstatisticas, new Random())
    validadorToken(ValidadorToken, '${jwt.segredo}')
    publicadorEventos(PublicadorEventos, ref('kafkaTemplate'))
    sorteioChegada(SorteioChegada, new SecureRandom())
    transmissorCorridas(TransmissorCorridas)
    motorCorridas(MotorCorridas) { bean ->
        simulacaoService = ref('simulacaoService')
        bean.destroyMethod = 'parar'
    }
    tratadorFalhasKafka(DefaultErrorHandler, new FixedBackOff(1000, 60))
    consumidorLargadas(ConsumidorLargadas) {
        corridaService = ref('corridaService')
    }
}

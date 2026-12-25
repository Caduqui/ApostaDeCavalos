package spring

import berranteiro.apostas.cotacao.ClienteCotacao
import berranteiro.apostas.mensageria.ConsumidorCorridas
import berranteiro.apostas.seguranca.EmissorToken
import berranteiro.apostas.seguranca.ValidadorToken
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.kafka.listener.DefaultErrorHandler
import org.springframework.util.backoff.FixedBackOff

beans = {
    codificadorSenha(BCryptPasswordEncoder)
    emissorToken(EmissorToken, '${jwt.segredo}')
    validadorToken(ValidadorToken, '${jwt.segredo}')
    clienteCotacao(ClienteCotacao, '${cotacao.url}')
    tratadorFalhasKafka(DefaultErrorHandler, new FixedBackOff(1000, 60))
    consumidorCorridas(ConsumidorCorridas) {
        bancaService = ref('bancaService')
        liquidacaoService = ref('liquidacaoService')
    }
}

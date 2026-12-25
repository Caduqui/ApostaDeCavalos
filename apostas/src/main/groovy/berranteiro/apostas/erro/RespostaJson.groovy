package berranteiro.apostas.erro

import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory

import java.time.Instant

trait RespostaJson {

    def tratar(NegocioException e) {
        responderErro(e.status, e.codigo, e.message)
    }

    def tratar(Exception e) {
        LoggerFactory.getLogger(RespostaJson).error('Erro inesperado', e)
        responderErro(500, 'ERRO_INESPERADO', 'Erro inesperado. Tente novamente.')
    }

    void responder(Object corpo, int status = 200) {
        render(status: status, contentType: 'application/json', encoding: 'UTF-8', text: new ObjectMapper().writeValueAsString(corpo))
    }

    void responderErro(int status, String codigo, String mensagem) {
        responder([status: status, codigo: codigo, mensagem: mensagem, timestamp: Instant.now().toString()], status)
    }

    Map lerCorpo() {
        try {
            ObjectMapper leitor = new ObjectMapper().enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
            Object corpo = leitor.readValue(request.inputStream, Object)
            if (corpo instanceof Map) {
                return corpo as Map
            }
        } catch (JsonProcessingException ignored) {
            throw NegocioException.invalido('Envie um JSON válido.')
        }
        throw NegocioException.invalido('Envie um objeto JSON.')
    }
}

package berranteiro.corridas

import berranteiro.corridas.erro.RespostaJson
import berranteiro.corridas.seguranca.ValidadorToken

class AutenticacaoInterceptor implements RespostaJson {

    ValidadorToken validadorToken

    AutenticacaoInterceptor() {
        match(controller: 'corrida', action: ~/criar|largar/)
    }

    boolean before() {
        if (validadorToken.usuarioId(request.getHeader('Authorization'))) {
            return true
        }
        responderErro(401, 'NAO_AUTENTICADO', 'Entre na sua conta para continuar.')
        return false
    }
}

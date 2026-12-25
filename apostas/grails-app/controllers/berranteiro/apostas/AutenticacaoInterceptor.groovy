package berranteiro.apostas

import berranteiro.apostas.erro.RespostaJson
import berranteiro.apostas.seguranca.ValidadorToken

class AutenticacaoInterceptor implements RespostaJson {

    ValidadorToken validadorToken

    AutenticacaoInterceptor() {
        matchAll()
                .excludes(controller: 'usuario')
                .excludes(controller: 'cotacao')
                .excludes(controller: 'banca', action: 'consultar')
                .excludes(controller: 'swagger')
                .excludes(controller: 'erro')
    }

    boolean before() {
        Long usuarioId = validadorToken.usuarioId(request.getHeader('Authorization'))
        if (usuarioId) {
            request.setAttribute('usuarioId', usuarioId)
            return true
        }
        responderErro(401, 'NAO_AUTENTICADO', 'Entre na sua conta para continuar.')
        return false
    }
}

package berranteiro.apostas

import berranteiro.apostas.erro.RespostaJson

class NotificacaoController implements RespostaJson {

    NotificacaoService notificacaoService

    def listar() {
        responder(notificacaoService.listar(request.getAttribute('usuarioId') as Long))
    }

    def marcarLidas() {
        notificacaoService.marcarLidas(request.getAttribute('usuarioId') as Long)
        render(status: 204)
    }
}

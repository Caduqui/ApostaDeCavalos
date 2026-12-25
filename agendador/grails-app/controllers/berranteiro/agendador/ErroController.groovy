package berranteiro.agendador

import berranteiro.agendador.erro.RespostaJson

import javax.servlet.RequestDispatcher

class ErroController implements RespostaJson {

    def naoEncontrado() {
        responderErro(404, 'RECURSO_NAO_ENCONTRADO', 'Recurso não encontrado.')
    }

    def metodoNaoPermitido() {
        responderErro(405, 'METODO_NAO_PERMITIDO', 'Método não permitido para este recurso.')
    }

    def inesperado() {
        Throwable causa = request.getAttribute(RequestDispatcher.ERROR_EXCEPTION) as Throwable
        tratar(new RuntimeException(causa))
    }
}

package berranteiro.agendador

import berranteiro.agendador.erro.RespostaJson

class AgendamentoController implements RespostaJson {

    AgendamentoService agendamentoService

    def listar() {
        responder(agendamentoService.listar())
    }
}

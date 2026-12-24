package berranteiro.corridas

import berranteiro.corridas.erro.NegocioException
import berranteiro.corridas.erro.RespostaJson

class CorridaController implements RespostaJson {

    CorridaService corridaService

    def listar() {
        responder(corridaService.listar(lerEstado(params.estado), lerIds(params.ids)))
    }

    def detalhar() {
        responder(corridaService.detalhar(params.long('id')))
    }

    def criar() {
        responder(corridaService.criar(new DadosCorrida(lerCorpo())), 201)
    }

    private static EstadoCorrida lerEstado(String valor) {
        if (!valor) {
            return null
        }
        EstadoCorrida estado = EstadoCorrida.values().find { it.name() == valor }
        if (!estado) {
            throw NegocioException.invalido('Estado de corrida inválido.')
        }
        return estado
    }

    private static List<Long> lerIds(String valor) {
        if (valor == null) {
            return null
        }
        List<String> ids = valor.tokenize(',')
        if (!ids.every { it.isLong() }) {
            throw NegocioException.invalido('A lista de ids é inválida.')
        }
        return ids*.toLong()
    }
}

package berranteiro.corridas

import berranteiro.corridas.erro.NegocioException
import berranteiro.corridas.erro.RespostaJson
import berranteiro.corridas.simulacao.TransmissorCorridas

import javax.servlet.AsyncContext

class CorridaController implements RespostaJson {

    CorridaService corridaService
    SimulacaoService simulacaoService
    TransmissorCorridas transmissorCorridas

    def listar() {
        responder(corridaService.listar(lerEstado(params.estado), lerIds(params.ids)))
    }

    def detalhar() {
        responder(corridaService.detalhar(params.long('id')))
    }

    def criar() {
        responder(corridaService.criar(new DadosCorrida(lerCorpo())), 201)
    }

    def largar() {
        responder(corridaService.largar(params.long('id')))
    }

    def acompanhar() {
        Long id = params.long('id')
        Map<String, Object> quadro = simulacaoService.quadro(id)
        response.contentType = 'text/event-stream;charset=UTF-8'
        response.setHeader('Cache-Control', 'no-cache')
        response.setHeader('X-Accel-Buffering', 'no')
        webRequest.renderView = false
        AsyncContext conexao = request.startAsync()
        conexao.timeout = 0
        transmissorCorridas.conectar(id, conexao, quadro)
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

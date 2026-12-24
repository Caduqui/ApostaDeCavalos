package berranteiro.apostas

import berranteiro.apostas.erro.RespostaJson

class ApostaController implements RespostaJson {

    ApostaService apostaService

    def registrar() {
        DadosAposta dados = new DadosAposta(lerCorpo())
        responder(apostaService.registrar(request.getAttribute('usuarioId') as Long, params.long('corridaId'), dados), 201)
    }

    def listar() {
        responder(apostaService.listar(request.getAttribute('usuarioId') as Long))
    }

    def listarCorridas() {
        responder(apostaService.listarCorridas(request.getAttribute('usuarioId') as Long))
    }
}

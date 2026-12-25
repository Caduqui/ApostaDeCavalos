package berranteiro.apostas

import berranteiro.apostas.erro.RespostaJson

class ApostaController implements RespostaJson {

    ApostaService apostaService

    def registrar() {
        DadosAposta dados = new DadosAposta(lerCorpo())
        responder(apostaService.registrar(request.getAttribute('usuarioId') as Long, params.long('corridaId'), dados), 201)
    }

    def estimar() {
        List<Integer> numeros = params.selecao?.tokenize(',')?.collect { it.isInteger() ? it.toInteger() : null }
        SelecaoAposta selecao = new SelecaoAposta(params.tipo, numeros, params.box == 'true')
        responder(apostaService.estimar(params.long('corridaId'), selecao))
    }

    def listar() {
        responder(apostaService.listar(request.getAttribute('usuarioId') as Long))
    }

    def listarCorridas() {
        responder(apostaService.listarCorridas(request.getAttribute('usuarioId') as Long))
    }
}

package berranteiro.apostas

import berranteiro.apostas.erro.RespostaJson

class CarteiraController implements RespostaJson {

    CarteiraService carteiraService

    def consultar() {
        responder(carteiraService.consultar(request.getAttribute('usuarioId') as Long))
    }

    def extrato() {
        responder(carteiraService.extrato(request.getAttribute('usuarioId') as Long))
    }

    def depositar() {
        Map dados = lerCorpo()
        BigDecimal valor = ValorMonetario.ler(dados.valor)
        responder(carteiraService.depositar(request.getAttribute('usuarioId') as Long, valor, Moeda.ler(dados.moeda)), 201)
    }
}

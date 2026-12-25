package berranteiro.apostas

import berranteiro.apostas.erro.RespostaJson

class BancaController implements RespostaJson {

    BancaService bancaService

    def consultar() {
        responder(bancaService.consultar(params.long('corridaId')))
    }
}

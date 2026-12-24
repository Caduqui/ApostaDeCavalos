package berranteiro.corridas

import berranteiro.corridas.erro.RespostaJson

class CavaloController implements RespostaJson {

    def listar() {
        responder(Cavalo.list(sort: 'nome').collect { Apresentador.cavalo(it) })
    }
}

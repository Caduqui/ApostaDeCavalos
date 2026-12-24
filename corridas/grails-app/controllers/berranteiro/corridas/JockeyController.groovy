package berranteiro.corridas

import berranteiro.corridas.erro.RespostaJson

class JockeyController implements RespostaJson {

    def listar() {
        responder(Jockey.list(sort: 'nome').collect { Apresentador.jockey(it) })
    }
}

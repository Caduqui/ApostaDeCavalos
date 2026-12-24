package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException
import berranteiro.apostas.erro.RespostaJson

class TabelaOddsController implements RespostaJson {

    TabelaOddsService tabelaOddsService

    def listar() {
        responder(tabelaOddsService.listar())
    }

    def criar() {
        responder(tabelaOddsService.criar(new DadosTabela(lerCorpo())), 201)
    }

    def alterar() {
        responder(tabelaOddsService.alterar(params.long('id'), new DadosTabela(lerCorpo())))
    }

    def associar() {
        Object tabelaId = lerCorpo().tabelaId
        if (!(tabelaId instanceof Integer)) {
            throw NegocioException.invalido('Escolha uma tabela.')
        }
        responder(tabelaOddsService.associar(params.long('corridaId'), tabelaId as Long))
    }
}

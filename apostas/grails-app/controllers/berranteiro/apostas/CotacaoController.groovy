package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException
import berranteiro.apostas.erro.RespostaJson

class CotacaoController implements RespostaJson {

    CotacaoService cotacaoService

    def consultar() {
        responder(cotacaoService.consultar())
    }

    def converter() {
        if (!params.valor?.isBigDecimal()) {
            throw NegocioException.invalido('Informe o valor em número.')
        }
        BigDecimal valor = ValorMonetario.ler(params.valor.toBigDecimal())
        responder(cotacaoService.converter(valor, Moeda.ler(params.de), Moeda.ler(params.para)))
    }
}

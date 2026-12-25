package berranteiro.apostas.odds

import berranteiro.apostas.TipoAposta

import java.math.RoundingMode

class CalculadoraPremios {

    private static final Map<TipoAposta, Integer> DIVISOR_LUCRO = [(TipoAposta.WIN): 1, (TipoAposta.PLACE): 2, (TipoAposta.SHOW): 4]

    static BigDecimal retorno(TipoAposta tipo, Odd odd) {
        return 1 + (odd.retorno - 1) / DIVISOR_LUCRO[tipo]
    }

    static BigDecimal retorno(TipoAposta tipo, List<Integer> combinacao, Map<Integer, Odd> odds) {
        return tipo.exotica ? CalculadoraExoticas.retorno(tipo, combinacao, odds) : retorno(tipo, odds[combinacao.first()])
    }

    static boolean acertou(TipoAposta tipo, List<Integer> selecao, boolean box, List<Integer> ordemChegada) {
        return tipo.exotica ?
                CalculadoraExoticas.acertou(tipo, selecao, box, ordemChegada) :
                selecao.first() in ordemChegada.take(tipo.posicoes)
    }

    static BigDecimal premio(BigDecimal valor, BigDecimal retorno) {
        return (valor * retorno).setScale(2, RoundingMode.DOWN)
    }
}

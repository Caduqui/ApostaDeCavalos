package berranteiro.apostas.odds

import berranteiro.apostas.TipoAposta

import java.math.RoundingMode

class CalculadoraPremios {

    private static final Map<TipoAposta, Integer> DIVISOR_LUCRO = [(TipoAposta.WIN): 1, (TipoAposta.PLACE): 2, (TipoAposta.SHOW): 4]

    static BigDecimal retorno(TipoAposta tipo, Odd odd) {
        return 1 + (odd.retorno - 1) / DIVISOR_LUCRO[tipo]
    }

    static boolean acertou(TipoAposta tipo, List<Integer> selecao, List<Integer> ordemChegada) {
        return selecao.first() in ordemChegada.take(tipo.posicoes)
    }

    static BigDecimal premio(BigDecimal valor, BigDecimal retorno) {
        return (valor * retorno).setScale(2, RoundingMode.DOWN)
    }
}

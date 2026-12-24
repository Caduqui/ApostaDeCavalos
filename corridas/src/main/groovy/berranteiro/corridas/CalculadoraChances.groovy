package berranteiro.corridas

import java.math.RoundingMode

class CalculadoraChances {

    private static final int ESCALA = 6
    private static final BigDecimal POSICAO_REFERENCIA = 10.5

    static List<BigDecimal> calcular(List<Cavalo> cavalos) {
        List<BigDecimal> forcas = cavalos.collect { forca(it) }
        BigDecimal total = forcas.sum() as BigDecimal
        List<BigDecimal> chances = forcas.collect { it.divide(total, ESCALA, RoundingMode.HALF_UP) }
        chances[0] += 1 - (chances.sum() as BigDecimal)
        return chances
    }

    private static BigDecimal forca(Cavalo cavalo) {
        BigDecimal aproveitamento = (cavalo.vitorias + 1) / (cavalo.corridas + 5)
        return aproveitamento * (POSICAO_REFERENCIA - cavalo.mediaPosicoes)
    }
}

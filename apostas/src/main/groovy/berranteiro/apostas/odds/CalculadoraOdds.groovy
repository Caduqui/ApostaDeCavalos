package berranteiro.apostas.odds

class CalculadoraOdds {

    static final BigDecimal BANCA_INICIAL = 10_000
    static final BigDecimal REPASSE = 0.85

    static Odd calcular(BigDecimal participacao, List<Odd> tabela) {
        BigDecimal lucro = REPASSE / participacao - 1
        List<Odd> ordenada = tabela.toSorted { it.lucroTeorico }
        return ordenada.findAll { it.lucroTeorico <= lucro }.with { it ? it.last() : ordenada.first() }
    }

    static BigDecimal participacao(BigDecimal chanceInicial, BigDecimal apostado, BigDecimal totalApostado) {
        return (BANCA_INICIAL * chanceInicial + apostado) / (BANCA_INICIAL + totalApostado)
    }
}

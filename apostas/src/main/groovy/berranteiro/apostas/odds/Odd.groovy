package berranteiro.apostas.odds

import groovy.transform.Immutable

@Immutable
class Odd {

    static final BigDecimal BASE_PREMIO = 2

    int numerador
    int denominador
    BigDecimal premio

    BigDecimal getLucroTeorico() {
        return numerador / denominador
    }

    BigDecimal getRetorno() {
        return premio / BASE_PREMIO
    }

    String toString() {
        return "${numerador}-${denominador}"
    }
}

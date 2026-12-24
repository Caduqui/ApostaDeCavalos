package berranteiro.apostas

import berranteiro.apostas.odds.Odd

class CavaloBanca {

    int numero
    String nome
    BigDecimal chanceInicial
    BigDecimal totalApostado = 0
    Integer numeradorFinal
    Integer denominadorFinal
    BigDecimal premioFinal

    static belongsTo = [banca: Banca]
    static transients = ['oddFinal']

    static constraints = {
        nome maxSize: 120
        chanceInicial scale: 6
        numeradorFinal nullable: true
        denominadorFinal nullable: true
        premioFinal nullable: true
    }

    static mapping = {
        id generator: 'identity'
        chanceInicial precision: 7, scale: 6
        totalApostado precision: 19, scale: 2
        premioFinal precision: 10, scale: 2
    }

    Odd getOddFinal() {
        return new Odd(numeradorFinal, denominadorFinal, premioFinal)
    }
}

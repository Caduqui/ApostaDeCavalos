package berranteiro.apostas

import berranteiro.apostas.odds.Odd

class TabelaOdds {

    String nome
    boolean padrao = false

    static hasMany = [linhas: LinhaOdds]
    static transients = ['odds']

    static constraints = {
        nome unique: true, maxSize: 80
    }

    static mapping = {
        id generator: 'identity'
        linhas cascade: 'all-delete-orphan'
    }

    List<Odd> getOdds() {
        return linhas.collect { new Odd(it.numerador, it.denominador, it.premio) }.sort { it.lucroTeorico }
    }
}

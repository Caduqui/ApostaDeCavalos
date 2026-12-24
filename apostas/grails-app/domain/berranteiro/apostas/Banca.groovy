package berranteiro.apostas

import berranteiro.apostas.odds.CalculadoraOdds
import berranteiro.apostas.odds.Odd

import java.time.Instant

class Banca {

    Long corridaId
    String nome
    EstadoBanca estado = EstadoBanca.ABERTA
    TabelaOdds tabela
    Instant largadaEm

    static hasMany = [cavalos: CavaloBanca]
    static transients = ['totalApostado', 'odds']

    static constraints = {
        corridaId unique: true
        nome maxSize: 120
        largadaEm nullable: true
    }

    static mapping = {
        id generator: 'identity'
        estado enumType: 'string'
    }

    BigDecimal getTotalApostado() {
        return cavalos.sum { it.totalApostado } as BigDecimal
    }

    Map<Integer, Odd> getOdds() {
        if (estado != EstadoBanca.ABERTA) {
            return cavalos.collectEntries { [it.numero, it.oddFinal] }
        }
        List<Odd> linhas = tabela.odds
        BigDecimal total = totalApostado
        return cavalos.collectEntries {
            [it.numero, CalculadoraOdds.calcular(CalculadoraOdds.participacao(it.chanceInicial, it.totalApostado, total), linhas)]
        }
    }
}

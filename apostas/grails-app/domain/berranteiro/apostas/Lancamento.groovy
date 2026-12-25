package berranteiro.apostas

import java.time.Instant

class Lancamento {

    TipoLancamento tipo
    String descricao
    BigDecimal valor
    BigDecimal saldoApos
    Moeda moeda
    BigDecimal valorOriginal
    BigDecimal cotacao
    Instant criadoEm = Instant.now()

    static belongsTo = [carteira: Carteira]

    static constraints = {
        descricao maxSize: 200
        cotacao scale: 6
    }

    static mapping = {
        id generator: 'identity'
        tipo enumType: 'string'
        moeda enumType: 'string'
        valor precision: 19, scale: 2
        saldoApos precision: 19, scale: 2
        valorOriginal precision: 19, scale: 2
        cotacao precision: 12, scale: 6
    }
}

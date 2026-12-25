package berranteiro.apostas

class LinhaOdds {

    int numerador
    int denominador
    BigDecimal premio

    static belongsTo = [tabela: TabelaOdds]

    static mapping = {
        id generator: 'identity'
        premio precision: 10, scale: 2
    }
}

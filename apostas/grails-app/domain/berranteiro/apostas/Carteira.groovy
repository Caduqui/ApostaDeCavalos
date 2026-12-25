package berranteiro.apostas

class Carteira {

    Usuario usuario
    BigDecimal saldo = 0

    static constraints = {
        usuario unique: true
        saldo min: 0.0, scale: 2
    }

    static mapping = {
        id generator: 'identity'
        saldo precision: 19, scale: 2
    }
}

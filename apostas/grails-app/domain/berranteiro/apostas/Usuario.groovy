package berranteiro.apostas

class Usuario {

    String nome
    String email
    String senhaHash

    static constraints = {
        nome maxSize: 120
        email unique: true, email: true, maxSize: 160
        senhaHash maxSize: 100
    }

    static mapping = {
        id generator: 'identity'
    }
}

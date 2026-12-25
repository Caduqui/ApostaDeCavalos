package berranteiro.apostas

import java.time.Instant

class Notificacao {

    Usuario usuario
    Long corridaId
    String mensagem
    BigDecimal valor
    boolean lida = false
    Instant criadaEm = Instant.now()

    static constraints = {
        mensagem maxSize: 300
    }

    static mapping = {
        id generator: 'identity'
        valor precision: 19, scale: 2
    }
}

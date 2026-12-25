package berranteiro.agendador

import java.time.Instant

class Agendamento {

    Long corridaId
    String nome
    Instant largadaPrevista
    EstadoAgendamento estado = EstadoAgendamento.PENDENTE

    static constraints = {
        corridaId unique: true
        nome maxSize: 120
    }

    static mapping = {
        id generator: 'identity'
        estado enumType: 'string'
    }
}

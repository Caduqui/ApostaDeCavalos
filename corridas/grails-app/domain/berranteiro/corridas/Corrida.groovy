package berranteiro.corridas

import java.time.Instant

class Corrida {

    String nome
    String local
    int distancia
    Instant largadaPrevista
    EstadoCorrida estado = EstadoCorrida.AGENDADA
    Instant iniciadaEm
    Instant finalizadaEm

    static hasMany = [participantes: Participante]

    static constraints = {
        nome maxSize: 120
        local maxSize: 120
        iniciadaEm nullable: true
        finalizadaEm nullable: true
    }

    static mapping = {
        id generator: 'identity'
        estado enumType: 'string'
        participantes sort: 'numero'
    }
}

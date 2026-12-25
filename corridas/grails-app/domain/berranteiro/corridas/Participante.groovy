package berranteiro.corridas

class Participante {

    Cavalo cavalo
    Jockey jockey
    int numero
    BigDecimal chanceInicial
    Integer ordemChegada

    static belongsTo = [corrida: Corrida]

    static constraints = {
        chanceInicial scale: 6
        ordemChegada nullable: true
    }

    static mapping = {
        id generator: 'identity'
        chanceInicial precision: 7, scale: 6
    }
}

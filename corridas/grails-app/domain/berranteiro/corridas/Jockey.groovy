package berranteiro.corridas

import java.time.LocalDate
import java.time.Period

class Jockey {

    String codigoExterno
    String nome
    String pais
    LocalDate nascimento
    int corridas
    int vitorias

    static transients = ['idade']

    static constraints = {
        codigoExterno unique: true, maxSize: 30
        nome maxSize: 120
        pais nullable: true, maxSize: 80
    }

    static mapping = {
        id generator: 'identity'
    }

    int getIdade() {
        return Period.between(nascimento, LocalDate.now()).years
    }

    void registrarResultado(int posicao) {
        corridas++
        if (posicao == 1) {
            vitorias++
        }
    }
}

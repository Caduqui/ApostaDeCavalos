package berranteiro.corridas

import java.math.RoundingMode
import java.time.LocalDate
import java.time.Period

class Cavalo {

    static final int LIMITE_ULTIMAS_POSICOES = 5

    String codigoExterno
    String nome
    Sexo sexo
    LocalDate nascimento
    int corridas
    int vitorias
    String ultimasPosicoes

    static transients = ['idade', 'derrotas', 'mediaPosicoes']

    static constraints = {
        codigoExterno unique: true, maxSize: 30
        nome maxSize: 120
        ultimasPosicoes maxSize: 30
    }

    static mapping = {
        id generator: 'identity'
        sexo enumType: 'string'
    }

    int getIdade() {
        return Period.between(nascimento, LocalDate.now()).years
    }

    int getDerrotas() {
        return corridas - vitorias
    }

    BigDecimal getMediaPosicoes() {
        List<BigDecimal> posicoes = ultimasPosicoes.split(',')*.toBigDecimal()
        return (posicoes.sum() as BigDecimal).divide(posicoes.size().toBigDecimal(), 1, RoundingMode.HALF_UP)
    }

    void registrarResultado(int posicao) {
        corridas++
        if (posicao == 1) {
            vitorias++
        }
        ultimasPosicoes = ([posicao] + ultimasPosicoes.split(',').toList()).take(LIMITE_ULTIMAS_POSICOES).join(',')
    }
}

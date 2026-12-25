package berranteiro.apostas

import java.time.Instant

class Aposta {

    Usuario usuario
    Banca banca
    TipoAposta tipo
    String selecao
    boolean box = false
    int combinacoes = 1
    BigDecimal valor
    BigDecimal custo
    EstadoAposta estado = EstadoAposta.PENDENTE
    BigDecimal premio = 0
    Instant criadaEm = Instant.now()

    static transients = ['numeros', 'rotulo']

    static constraints = {
        selecao maxSize: 40
    }

    static mapping = {
        id generator: 'identity'
        tipo enumType: 'string'
        estado enumType: 'string'
        valor precision: 19, scale: 2
        custo precision: 19, scale: 2
        premio precision: 19, scale: 2
    }

    List<Integer> getNumeros() {
        return selecao.split(',')*.toInteger()
    }

    String getRotulo() {
        return box ? "${tipo.rotulo} Box" : tipo.rotulo
    }
}

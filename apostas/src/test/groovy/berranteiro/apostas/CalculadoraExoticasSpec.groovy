package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException
import berranteiro.apostas.odds.CalculadoraExoticas
import berranteiro.apostas.odds.Odd
import spock.lang.Specification

import java.math.RoundingMode

class CalculadoraExoticasSpec extends Specification {

    static final List<Integer> CHEGADA = [4, 2, 5, 1, 3, 6]

    void '#tipo Box com #cavalos cavalos tem #combinacoes combinações'() {
        expect:
        CalculadoraExoticas.combinacoes(tipo, (1..cavalos).toList(), true).toSet().size() == combinacoes

        where:
        tipo                  | cavalos | combinacoes
        TipoAposta.EXACTA     | 5       | 20
        TipoAposta.QUINELLA   | 5       | 10
        TipoAposta.TRIFECTA   | 4       | 24
        TipoAposta.SUPERFECTA | 5       | 120
        TipoAposta.SUPERFECTA | 10      | 5040
    }

    void '#tipo em #selecao, box #box: acerto #acerto'() {
        expect:
        CalculadoraExoticas.acertou(tipo, selecao, box, CHEGADA) == acerto

        where:
        tipo                  | selecao      | box   | acerto
        TipoAposta.EXACTA     | [4, 2]       | false | true
        TipoAposta.EXACTA     | [2, 4]       | false | false
        TipoAposta.EXACTA     | [2, 1, 4]    | true  | true
        TipoAposta.QUINELLA   | [2, 4]       | false | true
        TipoAposta.QUINELLA   | [2, 5]       | false | false
        TipoAposta.QUINELLA   | [6, 4, 2]    | true  | true
        TipoAposta.TRIFECTA   | [4, 2, 5]    | false | true
        TipoAposta.TRIFECTA   | [4, 5, 2]    | false | false
        TipoAposta.TRIFECTA   | [5, 4, 2, 6] | true  | true
        TipoAposta.TRIFECTA   | [5, 4, 1, 6] | true  | false
        TipoAposta.SUPERFECTA | [4, 2, 5, 1] | false | true
        TipoAposta.SUPERFECTA | [4, 2, 1, 5] | false | false
    }

    void 'retorno segue a probabilidade de Harville'() {
        given:
        Map<Integer, Odd> iguais = (1..4).collectEntries { [it, new Odd(3, 1, 8.00)] }

        expect:
        CalculadoraExoticas.retorno(tipo, selecao, iguais).setScale(4, RoundingMode.HALF_UP) == retorno

        where:
        tipo                  | selecao      | retorno
        TipoAposta.EXACTA     | [1, 2]       | 9.6
        TipoAposta.QUINELLA   | [1, 2]       | 4.8
        TipoAposta.TRIFECTA   | [1, 2, 3]    | 19.2
        TipoAposta.SUPERFECTA | [1, 2, 3, 4] | 19.2
    }

    void 'retorno respeita o mínimo e o teto'() {
        given:
        Map<Integer, Odd> odds = [1: new Odd(1, 5, 2.40), 2: new Odd(1, 5, 2.40)] + (3..10).collectEntries { [it, new Odd(50, 1, 102.00)] }

        expect:
        CalculadoraExoticas.retorno(TipoAposta.QUINELLA, [1, 2], odds) == 1.1
        CalculadoraExoticas.retorno(TipoAposta.SUPERFECTA, [3, 4, 5, 6], odds) == 5000
    }

    void 'recusa seleção #numeros em #tipo, box #box'() {
        when:
        new SelecaoAposta(tipo, numeros, box)

        then:
        NegocioException e = thrown()
        e.status == 400

        where:
        tipo      | numeros       | box
        'WIN'     | [1, 2]        | false
        'WIN'     | [1]           | true
        'EXACTA'  | [1]           | false
        'EXACTA'  | [1, 1]        | false
        'EXACTA'  | [1, 2, 3]     | false
        'EXACTA'  | [1]           | true
        'EXACTA'  | null          | false
        'OUTRA'   | [1]           | false
    }
}

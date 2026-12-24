package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException
import groovy.transform.Immutable

@Immutable
class ValorMonetario {

    static final BigDecimal LIMITE = 100_000

    BigDecimal original
    Moeda moeda
    BigDecimal cotacao
    BigDecimal emReais

    static ValorMonetario emReais(BigDecimal valor) {
        return new ValorMonetario(original: valor, moeda: Moeda.BRL, cotacao: 1.0, emReais: valor)
    }

    ValorMonetario vezes(int quantidade) {
        return new ValorMonetario(original: original * quantidade, moeda: moeda, cotacao: cotacao, emReais: emReais * quantidade)
    }

    static BigDecimal ler(Object valor) {
        if (!(valor instanceof Number)) {
            throw NegocioException.invalido('Informe o valor em número.')
        }
        BigDecimal decimal = new BigDecimal(valor.toString())
        if (decimal <= 0 || decimal > LIMITE || decimal.stripTrailingZeros().scale() > 2) {
            throw NegocioException.invalido("O valor deve ser maior que zero, até ${LIMITE}, com até duas casas decimais.")
        }
        return decimal
    }
}

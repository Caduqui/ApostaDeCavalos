package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException
import berranteiro.apostas.odds.Odd

class DadosTabela {

    static final int MAXIMO_LINHAS = 60

    private static final int TAMANHO_NOME = 80
    private static final int MAXIMO_ODD = 1000
    private static final BigDecimal MAXIMO_PREMIO = 10_000

    final String nome
    final List<Odd> linhas

    DadosTabela(Map corpo) {
        nome = lerNome(corpo.nome)
        linhas = lerLinhas(corpo.linhas)
    }

    private static String lerNome(Object valor) {
        String nome = valor?.toString()?.trim()
        if (!nome || nome.size() > TAMANHO_NOME) {
            throw NegocioException.invalido("Informe o nome da tabela com até ${TAMANHO_NOME} caracteres.")
        }
        return nome
    }

    private static List<Odd> lerLinhas(Object valor) {
        if (!(valor instanceof List) || valor.empty || valor.size() > MAXIMO_LINHAS || !valor.every { it instanceof Map }) {
            throw NegocioException.invalido("A tabela deve ter de 1 a ${MAXIMO_LINHAS} linhas.")
        }
        List<Odd> linhas = valor.collect { new Odd(lerInteiro(it.numerador), lerInteiro(it.denominador), lerPremio(it.premio)) }
        if (linhas*.lucroTeorico.toUnique().size() != linhas.size()) {
            throw NegocioException.invalido('A tabela tem odds repetidas.')
        }
        return linhas
    }

    private static int lerInteiro(Object valor) {
        if (!(valor instanceof Integer) || !(valor in 1..MAXIMO_ODD)) {
            throw NegocioException.invalido("Os números da odd devem ser inteiros de 1 a ${MAXIMO_ODD}.")
        }
        return valor
    }

    private static BigDecimal lerPremio(Object valor) {
        BigDecimal premio = valor instanceof Number ? new BigDecimal(valor.toString()) : 0
        if (premio <= Odd.BASE_PREMIO || premio > MAXIMO_PREMIO || premio.stripTrailingZeros().scale() > 2) {
            throw NegocioException.invalido("O prêmio deve ser maior que ${Odd.BASE_PREMIO}, até ${MAXIMO_PREMIO}, com até duas casas.")
        }
        return premio
    }
}

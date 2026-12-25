package berranteiro.apostas.odds

import berranteiro.apostas.TipoAposta

import java.math.MathContext

class CalculadoraExoticas {

    static final BigDecimal REPASSE = 0.80
    static final BigDecimal RETORNO_MINIMO = 1.1
    static final BigDecimal RETORNO_MAXIMO = 5000

    static List<List<Integer>> combinacoes(TipoAposta tipo, List<Integer> selecao, boolean box) {
        if (!box) {
            return [normalizar(tipo, selecao)]
        }
        List<List<Integer>> grupos = selecao.subsequences().findAll { it.size() == tipo.posicoes }*.sort(false)
        return tipo.ordenada ? grupos.collectMany { it.permutations().toList() } : grupos
    }

    static boolean acertou(TipoAposta tipo, List<Integer> selecao, boolean box, List<Integer> ordemChegada) {
        return combinacaoVencedora(tipo, ordemChegada) in combinacoes(tipo, selecao, box)
    }

    static List<Integer> combinacaoVencedora(TipoAposta tipo, List<Integer> ordemChegada) {
        return normalizar(tipo, ordemChegada.take(tipo.posicoes))
    }

    static BigDecimal retorno(TipoAposta tipo, List<Integer> combinacao, Map<Integer, Odd> odds) {
        Map<Integer, BigDecimal> chances = calcularChances(odds)
        BigDecimal probabilidade = tipo.ordenada ?
                probabilidadeOrdenada(combinacao, chances) :
                combinacao.permutations().sum { probabilidadeOrdenada(it, chances) } as BigDecimal
        BigDecimal retorno = REPASSE.divide(probabilidade, MathContext.DECIMAL64)
        return retorno.max(RETORNO_MINIMO).min(RETORNO_MAXIMO)
    }

    private static Map<Integer, BigDecimal> calcularChances(Map<Integer, Odd> odds) {
        Map<Integer, BigDecimal> pesos = odds.collectEntries { numero, odd -> [numero, 1.0.divide(odd.retorno, MathContext.DECIMAL64)] }
        BigDecimal total = pesos.values().sum() as BigDecimal
        return pesos.collectEntries { numero, peso -> [numero, peso.divide(total, MathContext.DECIMAL64)] }
    }

    private static BigDecimal probabilidadeOrdenada(List<Integer> ordem, Map<Integer, BigDecimal> chances) {
        BigDecimal restante = 1
        BigDecimal probabilidade = 1
        ordem.each { numero ->
            probabilidade = probabilidade.multiply(chances[numero].divide(restante, MathContext.DECIMAL64), MathContext.DECIMAL64)
            restante -= chances[numero]
        }
        return probabilidade
    }

    private static List<Integer> normalizar(TipoAposta tipo, List<Integer> numeros) {
        return tipo.ordenada ? numeros : numeros.sort(false)
    }
}

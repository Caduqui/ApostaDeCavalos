package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException

class DadosAposta {

    final TipoAposta tipo
    final List<Integer> selecao
    final BigDecimal valor
    final Moeda moeda

    DadosAposta(Map corpo) {
        tipo = TipoAposta.ler(corpo.tipo)
        selecao = lerSelecao(corpo.selecao)
        valor = ValorMonetario.ler(corpo.valor)
        moeda = Moeda.ler(corpo.moeda)
    }

    private static List<Integer> lerSelecao(Object valor) {
        if (!(valor instanceof List) || valor.size() != 1 || !valor.every { it instanceof Integer }) {
            throw NegocioException.invalido('Selecione um cavalo.')
        }
        return valor
    }
}

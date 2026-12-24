package berranteiro.apostas

class DadosAposta {

    final SelecaoAposta selecao
    final BigDecimal valor
    final Moeda moeda

    DadosAposta(Map corpo) {
        selecao = new SelecaoAposta(corpo.tipo, corpo.selecao, corpo.box)
        valor = ValorMonetario.ler(corpo.valor)
        moeda = Moeda.ler(corpo.moeda)
    }
}

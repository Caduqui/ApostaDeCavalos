package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException
import berranteiro.apostas.odds.CalculadoraExoticas

class SelecaoAposta {

    static final int MAXIMO_CAVALOS = 10

    final TipoAposta tipo
    final List<Integer> numeros
    final boolean box

    @Lazy
    List<List<Integer>> combinacoes = CalculadoraExoticas.combinacoes(tipo, numeros, box)

    SelecaoAposta(Object tipo, Object numeros, Object box) {
        this.tipo = TipoAposta.ler(tipo)
        this.box = box == true
        if (this.box && !this.tipo.exotica) {
            throw NegocioException.invalido('Box só vale para apostas exóticas.')
        }
        this.numeros = lerNumeros(numeros)
    }

    String getRotulo() {
        return box ? "${tipo.rotulo} Box" : tipo.rotulo
    }

    private List<Integer> lerNumeros(Object valor) {
        if (!(valor instanceof List) || !valor.every { it instanceof Integer } || valor.toUnique().size() != valor.size()) {
            throw NegocioException.invalido('Selecione cavalos diferentes.')
        }
        int esperado = tipo.exotica ? tipo.posicoes : 1
        boolean quantidadeValida = box ? valor.size() in esperado..MAXIMO_CAVALOS : valor.size() == esperado
        if (!quantidadeValida) {
            throw NegocioException.invalido("Selecione ${box ? 'pelo menos ' : ''}${esperado} ${esperado == 1 ? 'cavalo' : 'cavalos'}.")
        }
        return valor
    }
}

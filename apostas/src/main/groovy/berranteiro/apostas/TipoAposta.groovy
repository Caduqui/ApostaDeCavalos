package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException

enum TipoAposta {
    WIN('Win', 1),
    PLACE('Place', 2),
    SHOW('Show', 3)

    final String rotulo
    final int posicoes

    TipoAposta(String rotulo, int posicoes) {
        this.rotulo = rotulo
        this.posicoes = posicoes
    }

    static TipoAposta ler(Object valor) {
        TipoAposta tipo = values().find { it.name() == valor }
        if (!tipo) {
            throw NegocioException.invalido("Escolha um tipo de aposta: ${values()*.name().join(', ')}.")
        }
        return tipo
    }
}

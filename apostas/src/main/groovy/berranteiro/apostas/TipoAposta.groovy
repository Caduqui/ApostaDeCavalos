package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException

enum TipoAposta {
    WIN('Win', 1, false, false),
    PLACE('Place', 2, false, false),
    SHOW('Show', 3, false, false),
    EXACTA('Exacta', 2, true, true),
    QUINELLA('Quinella', 2, true, false),
    TRIFECTA('Trifecta', 3, true, true),
    SUPERFECTA('Superfecta', 4, true, true)

    final String rotulo
    final int posicoes
    final boolean exotica
    final boolean ordenada

    TipoAposta(String rotulo, int posicoes, boolean exotica, boolean ordenada) {
        this.rotulo = rotulo
        this.posicoes = posicoes
        this.exotica = exotica
        this.ordenada = ordenada
    }

    static TipoAposta ler(Object valor) {
        TipoAposta tipo = values().find { it.name() == valor }
        if (!tipo) {
            throw NegocioException.invalido("Escolha um tipo de aposta: ${values()*.name().join(', ')}.")
        }
        return tipo
    }
}

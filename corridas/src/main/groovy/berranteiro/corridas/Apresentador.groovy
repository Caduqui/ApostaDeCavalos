package berranteiro.corridas

class Apresentador {

    static Map<String, Object> cavalo(Cavalo cavalo) {
        return [
                id           : cavalo.id,
                nome         : cavalo.nome,
                sexo         : cavalo.sexo.name(),
                idade        : cavalo.idade,
                corridas     : cavalo.corridas,
                vitorias     : cavalo.vitorias,
                derrotas     : cavalo.derrotas,
                mediaPosicoes: cavalo.mediaPosicoes,
        ]
    }

    static Map<String, Object> jockey(Jockey jockey) {
        return [
                id      : jockey.id,
                nome    : jockey.nome,
                pais    : jockey.pais,
                idade   : jockey.idade,
                corridas: jockey.corridas,
                vitorias: jockey.vitorias,
        ]
    }
}

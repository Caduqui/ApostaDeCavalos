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

    static Map<String, Object> corrida(Corrida corrida) {
        return [
                id               : corrida.id,
                nome             : corrida.nome,
                local            : corrida.local,
                distancia        : corrida.distancia,
                largadaPrevista  : corrida.largadaPrevista.toString(),
                estado           : corrida.estado.name(),
                iniciadaEm       : corrida.iniciadaEm?.toString(),
                finalizadaEm     : corrida.finalizadaEm?.toString(),
                quantidadeCavalos: corrida.participantes.size(),
        ]
    }

    static Map<String, Object> corridaDetalhada(Corrida corrida) {
        boolean finalizada = corrida.estado == EstadoCorrida.FINALIZADA
        return this.corrida(corrida) + [
                participantes: corrida.participantes.sort { it.numero }.collect {
                    [
                            numero       : it.numero,
                            chanceInicial: it.chanceInicial,
                            posicaoFinal : finalizada ? it.ordemChegada : null,
                            cavalo       : cavalo(it.cavalo),
                            jockey       : jockey(it.jockey),
                    ]
                },
        ]
    }
}

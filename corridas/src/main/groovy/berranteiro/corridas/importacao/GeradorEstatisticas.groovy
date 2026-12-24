package berranteiro.corridas.importacao

import groovy.transform.CompileStatic

@CompileStatic
class GeradorEstatisticas {

    private static final int POSICAO_MAXIMA = 10

    private final Random sorteio

    GeradorEstatisticas(Random sorteio = new Random()) {
        this.sorteio = sorteio
    }

    Map<String, Object> gerar() {
        double talento = sorteio.nextDouble()
        int corridas = 5 + sorteio.nextInt(36)
        int vitorias = Math.round(corridas * (0.03d + talento * 0.32d)) as int
        List<Integer> posicoes = (1..5).collect { sortearPosicao(talento) }
        return [corridas: corridas, vitorias: vitorias, ultimasPosicoes: posicoes.join(',')] as Map<String, Object>
    }

    private int sortearPosicao(double talento) {
        double esperada = 1 + (1 - talento) * 6
        long posicao = Math.round(esperada + sorteio.nextGaussian() * 1.5d)
        return Math.max(1L, Math.min(POSICAO_MAXIMA as long, posicao)) as int
    }
}

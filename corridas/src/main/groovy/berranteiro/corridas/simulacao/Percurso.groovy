package berranteiro.corridas.simulacao

import groovy.transform.CompileStatic

@CompileStatic
class Percurso {

    static final long DURACAO_VENCEDOR_MS = 24_000
    static final double PROGRESSO_FINAL = 100d

    private static final long INTERVALO_MINIMO_MS = 300
    private static final int VARIACAO_INTERVALO_MS = 500
    private static final double OSCILACAO_MAXIMA = 0.12d

    private final Map<Integer, Long> chegadas = [:]
    private final Map<Integer, Double> oscilacoes = [:]

    Percurso(long semente, List<Integer> ordemChegada) {
        Random sorteio = new Random(semente)
        long chegada = DURACAO_VENCEDOR_MS
        ordemChegada.each { Integer numero ->
            chegadas[numero] = chegada
            oscilacoes[numero] = (sorteio.nextDouble() * 2 - 1) * OSCILACAO_MAXIMA
            chegada += INTERVALO_MINIMO_MS + sorteio.nextInt(VARIACAO_INTERVALO_MS)
        }
    }

    long getDuracaoMs() {
        return chegadas.values().max()
    }

    Map<Integer, Double> progressoEm(long decorridoMs) {
        return chegadas.collectEntries { Integer numero, Long chegada ->
            [numero, calcularProgresso(decorridoMs, chegada, oscilacoes[numero])]
        }
    }

    List<Integer> classificacaoEm(long decorridoMs) {
        Map<Integer, Double> progresso = progressoEm(decorridoMs)
        return chegadas.keySet().toList().sort(false) { Integer a, Integer b ->
            progresso[b] <=> progresso[a] ?: chegadas[a] <=> chegadas[b]
        }
    }

    private static double calcularProgresso(long decorridoMs, long chegada, double oscilacao) {
        double fracao = Math.max(0d, Math.min(1d, (decorridoMs / chegada) as double))
        return PROGRESSO_FINAL * (fracao + oscilacao * Math.sin(2 * Math.PI * fracao))
    }
}

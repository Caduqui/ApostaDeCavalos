package berranteiro.corridas.simulacao

import groovy.transform.CompileStatic

@CompileStatic
class SorteioChegada {

    private final Random sorteio

    SorteioChegada(Random sorteio) {
        this.sorteio = sorteio
    }

    List<Integer> sortear(Map<Integer, BigDecimal> chances) {
        Map<Integer, Double> restantes = chances.collectEntries { Integer numero, BigDecimal chance -> [numero, chance.doubleValue()] }
        List<Integer> ordem = []
        while (restantes) {
            Integer escolhido = sortearUm(restantes)
            ordem << escolhido
            restantes.remove(escolhido)
        }
        return ordem
    }

    private Integer sortearUm(Map<Integer, Double> restantes) {
        double ponto = sorteio.nextDouble() * (restantes.values().sum() as double)
        for (Map.Entry<Integer, Double> item : restantes.entrySet()) {
            ponto -= item.value
            if (ponto < 0) {
                return item.key
            }
        }
        return restantes.keySet().last()
    }
}

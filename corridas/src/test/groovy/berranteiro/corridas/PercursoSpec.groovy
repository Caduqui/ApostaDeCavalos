package berranteiro.corridas

import berranteiro.corridas.simulacao.Percurso
import berranteiro.corridas.simulacao.SorteioChegada
import spock.lang.Specification

class PercursoSpec extends Specification {

    void 'larga em zero, nunca recua e termina na ordem sorteada'() {
        given:
        List<Integer> ordem = [3, 1, 5, 2, 6, 4]
        Percurso percurso = new Percurso(semente, ordem)
        List<Map<Integer, Double>> quadros = (0..percurso.duracaoMs).step(500).collect { percurso.progressoEm(it) }

        expect:
        quadros.first().values().every { it == 0 }
        ordem.every { numero -> quadros.collate(2, 1, false).every { a, b -> b[numero] >= a[numero] } }
        percurso.progressoEm(percurso.duracaoMs).values().every { it.round(6) == 100 }
        percurso.classificacaoEm(percurso.duracaoMs) == ordem
        percurso.duracaoMs < 35_000

        where:
        semente << (1..20)
    }

    void 'o sorteio respeita as chances'() {
        given:
        SorteioChegada sorteio = new SorteioChegada(new Random(42))
        Map<Integer, BigDecimal> chances = [1: 0.6, 2: 0.3, 3: 0.1]

        when:
        List<List<Integer>> ordens = (1..5000).collect { sorteio.sortear(chances) }

        then:
        ordens.every { it.toSorted() == [1, 2, 3] }
        Math.abs(ordens.count { it[0] == 1 } / 5000 - 0.6) < 0.03
        Math.abs(ordens.count { it[0] == 3 } / 5000 - 0.1) < 0.03
    }
}

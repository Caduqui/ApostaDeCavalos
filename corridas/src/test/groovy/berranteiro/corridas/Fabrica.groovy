package berranteiro.corridas

import java.time.LocalDate

class Fabrica {

    static void gravarElenco(int quantidade = 12) {
        (1..quantidade).each {
            new Cavalo(codigoExterno: "C${it}", nome: "Cavalo ${it}", sexo: Sexo.MACHO, nascimento: LocalDate.of(2020, 1, 1),
                    corridas: 10, vitorias: it % 5, ultimasPosicoes: '1,2,3').save(failOnError: true)
            new Jockey(codigoExterno: "J${it}", nome: "Jockey ${it}", nascimento: LocalDate.of(1990, 1, 1),
                    corridas: 10, vitorias: 2).save(failOnError: true, flush: true)
        }
    }

    static Map corpoCorrida(Map extras = [:]) {
        return [nome: 'Teste', local: 'Pista', distancia: 1600, largadaPrevista: '2999-01-01T10:00:00Z'] + extras
    }
}

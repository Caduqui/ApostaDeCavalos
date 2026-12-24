package berranteiro.apostas

import berranteiro.apostas.odds.Odd

class Fabrica {

    static final List<Odd> LINHAS = [
            new Odd(1, 5, 2.40), new Odd(1, 1, 4.00), new Odd(2, 1, 6.00),
            new Odd(5, 1, 12.00), new Odd(10, 1, 22.00), new Odd(50, 1, 102.00),
    ]

    static TabelaOdds gravarTabela(boolean padrao = true, String nome = 'Padrão') {
        TabelaOdds tabela = new TabelaOdds(nome: nome, padrao: padrao)
        LINHAS.each { tabela.addToLinhas(new LinhaOdds(numerador: it.numerador, denominador: it.denominador, premio: it.premio)) }
        return tabela.save(failOnError: true, flush: true)
    }

    static Map eventoCriada(Long corridaId = 1) {
        return [
                corridaId    : corridaId,
                nome         : 'Prêmio Teste',
                participantes: [0.40, 0.25, 0.14, 0.10, 0.07, 0.04].withIndex().collect { chance, i ->
                    [numero: i + 1, cavalo: "Cavalo ${i + 1}", chanceInicial: chance]
                },
        ]
    }
}

package berranteiro.apostas

import berranteiro.apostas.odds.CalculadoraOdds
import berranteiro.apostas.odds.Odd

class Apresentador {

    static Map<String, Object> lancamento(Lancamento lancamento) {
        return [
                id           : lancamento.id,
                tipo         : lancamento.tipo.name(),
                descricao    : lancamento.descricao,
                valor        : lancamento.valor,
                saldoApos    : lancamento.saldoApos,
                moeda        : lancamento.moeda.name(),
                valorOriginal: lancamento.valorOriginal,
                cotacao      : lancamento.cotacao,
                criadoEm     : lancamento.criadoEm.toString(),
        ]
    }

    static Map<String, Object> banca(Banca banca) {
        Map<Integer, Odd> odds = banca.odds
        List<CavaloBanca> porChance = banca.cavalos.sort { a, b ->
            odds[a.numero].lucroTeorico <=> odds[b.numero].lucroTeorico ?: b.chanceInicial <=> a.chanceInicial ?: a.numero <=> b.numero
        }
        return [
                corridaId: banca.corridaId,
                estado   : banca.estado.name(),
                total    : CalculadoraOdds.BANCA_INICIAL + banca.totalApostado,
                tabela   : [id: banca.tabela.id, nome: banca.tabela.nome],
                favorito : porChance.first().numero,
                azarao   : porChance.last().numero,
                cavalos  : banca.cavalos.sort { it.numero }.collect {
                    [numero: it.numero, nome: it.nome, odd: odds[it.numero].toString(), premio: odds[it.numero].premio]
                },
        ]
    }
}

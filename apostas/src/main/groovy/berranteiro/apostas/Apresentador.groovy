package berranteiro.apostas

import berranteiro.apostas.odds.CalculadoraOdds
import berranteiro.apostas.odds.CalculadoraPremios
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
                    Odd odd = odds[it.numero]
                    [numero: it.numero, nome: it.nome, odd: odd.toString(), premio: odd.premio, retornos: retornos(odd)]
                },
        ]
    }

    static Map<String, Object> tabela(TabelaOdds tabela) {
        return [
                id    : tabela.id,
                nome  : tabela.nome,
                padrao: tabela.padrao,
                linhas: tabela.odds.collect { [numerador: it.numerador, denominador: it.denominador, premio: it.premio] },
        ]
    }

    static Map<String, Object> aposta(Aposta aposta) {
        return [
                id         : aposta.id,
                corridaId  : aposta.banca.corridaId,
                corrida    : aposta.banca.nome,
                tipo       : aposta.tipo.name(),
                cavalos    : aposta.numeros.collect { numero ->
                    [numero: numero, nome: aposta.banca.cavalos.find { it.numero == numero }.nome]
                },
                box        : aposta.box,
                combinacoes: aposta.combinacoes,
                valor      : aposta.valor,
                custo      : aposta.custo,
                estado     : aposta.estado.name(),
                premio     : aposta.premio,
                criadaEm   : aposta.criadaEm.toString(),
        ]
    }

    static Map<String, Object> notificacao(Notificacao notificacao) {
        return [
                id       : notificacao.id,
                corridaId: notificacao.corridaId,
                mensagem : notificacao.mensagem,
                valor    : notificacao.valor,
                lida     : notificacao.lida,
                criadaEm : notificacao.criadaEm.toString(),
        ]
    }

    private static Map<String, BigDecimal> retornos(Odd odd) {
        return [TipoAposta.WIN, TipoAposta.PLACE, TipoAposta.SHOW].collectEntries { [it.name(), CalculadoraPremios.retorno(it, odd)] }
    }
}

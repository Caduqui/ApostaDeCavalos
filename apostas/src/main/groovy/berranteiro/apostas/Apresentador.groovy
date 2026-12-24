package berranteiro.apostas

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
}

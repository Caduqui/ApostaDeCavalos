package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException
import grails.gorm.transactions.ReadOnly
import grails.gorm.transactions.Transactional

class CarteiraService {

    static final int LIMITE_EXTRATO = 200

    CotacaoService cotacaoService

    @ReadOnly
    Map<String, Object> consultar(Long usuarioId) {
        return [saldo: buscar(usuarioId).saldo, moeda: Moeda.BRL.name()]
    }

    @ReadOnly
    List<Map<String, Object>> extrato(Long usuarioId) {
        List<Lancamento> lancamentos = Lancamento.findAllByCarteira(buscar(usuarioId), [max: LIMITE_EXTRATO, sort: 'id', order: 'desc'])
        return lancamentos.collect { Apresentador.lancamento(it) }
    }

    @Transactional
    Map<String, Object> depositar(Long usuarioId, BigDecimal valor, Moeda moeda) {
        ValorMonetario deposito = cotacaoService.paraReais(valor, moeda)
        return Apresentador.lancamento(creditar(usuarioId, TipoLancamento.DEPOSITO, 'Depósito', deposito))
    }

    @Transactional
    Lancamento creditar(Long usuarioId, TipoLancamento tipo, String descricao, ValorMonetario valor) {
        return lancar(usuarioId, tipo, descricao, valor, valor.emReais)
    }

    @Transactional
    Lancamento debitar(Long usuarioId, TipoLancamento tipo, String descricao, ValorMonetario valor) {
        return lancar(usuarioId, tipo, descricao, valor, -valor.emReais)
    }

    private static Lancamento lancar(Long usuarioId, TipoLancamento tipo, String descricao, ValorMonetario valor, BigDecimal movimento) {
        if (movimento == 0) {
            throw NegocioException.invalido('O valor convertido em reais é menor que um centavo.')
        }
        Carteira carteira = travar(usuarioId)
        if (carteira.saldo + movimento < 0) {
            throw NegocioException.conflito('SALDO_INSUFICIENTE', 'Saldo insuficiente. Faça um depósito para continuar.')
        }
        carteira.saldo += movimento
        carteira.save(failOnError: true)
        return new Lancamento(
                carteira: carteira,
                tipo: tipo,
                descricao: descricao,
                valor: movimento,
                saldoApos: carteira.saldo,
                moeda: valor.moeda,
                valorOriginal: valor.original,
                cotacao: valor.cotacao,
        ).save(failOnError: true, flush: true)
    }

    private static Carteira travar(Long usuarioId) {
        Long id = Carteira.where { usuario.id == usuarioId }.projections { property('id') }.get() as Long
        return existente(id ? Carteira.lock(id) : null)
    }

    private static Carteira buscar(Long usuarioId) {
        return existente(Carteira.where { usuario.id == usuarioId }.get())
    }

    private static Carteira existente(Carteira carteira) {
        if (!carteira) {
            throw NegocioException.naoEncontrado('Carteira não encontrada.')
        }
        return carteira
    }
}

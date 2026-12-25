package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException
import grails.gorm.transactions.ReadOnly
import grails.gorm.transactions.Transactional

class TabelaOddsService {

    BancaService bancaService

    @ReadOnly
    List<Map<String, Object>> listar() {
        return TabelaOdds.list(sort: 'id').collect { Apresentador.tabela(it) }
    }

    @Transactional
    Map<String, Object> criar(DadosTabela dados) {
        return gravar(new TabelaOdds(), dados)
    }

    @Transactional
    Map<String, Object> alterar(Long id, DadosTabela dados) {
        TabelaOdds tabela = buscar(id)
        tabela.linhas.toList().each {
            tabela.removeFromLinhas(it)
            it.delete()
        }
        return gravar(tabela, dados)
    }

    @Transactional
    Map<String, Object> associar(Long corridaId, Long tabelaId) {
        Banca banca = bancaService.travar(corridaId)
        if (banca.estado != EstadoBanca.ABERTA) {
            throw NegocioException.conflito('APOSTAS_ENCERRADAS', 'A tabela só pode mudar antes da largada.')
        }
        banca.tabela = buscar(tabelaId)
        banca.save(failOnError: true)
        return Apresentador.banca(banca)
    }

    private static Map<String, Object> gravar(TabelaOdds tabela, DadosTabela dados) {
        TabelaOdds homonima = TabelaOdds.findByNome(dados.nome)
        if (homonima && homonima.id != tabela.id) {
            throw NegocioException.conflito('NOME_EM_USO', 'Já existe uma tabela com este nome.')
        }
        tabela.nome = dados.nome
        dados.linhas.each {
            tabela.addToLinhas(new LinhaOdds(numerador: it.numerador, denominador: it.denominador, premio: it.premio))
        }
        tabela.save(failOnError: true, flush: true)
        return Apresentador.tabela(tabela)
    }

    private static TabelaOdds buscar(Long id) {
        TabelaOdds tabela = id ? TabelaOdds.get(id) : null
        if (!tabela) {
            throw NegocioException.naoEncontrado('Tabela não encontrada.')
        }
        return tabela
    }
}

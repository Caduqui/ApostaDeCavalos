package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException
import berranteiro.apostas.odds.CalculadoraPremios
import berranteiro.apostas.odds.Odd
import grails.gorm.transactions.ReadOnly
import grails.gorm.transactions.Transactional

class ApostaService {

    static final int LIMITE_LISTA = 200

    BancaService bancaService
    CarteiraService carteiraService
    CotacaoService cotacaoService

    @Transactional
    Map<String, Object> registrar(Long usuarioId, Long corridaId, DadosAposta dados) {
        ValorMonetario valor = cotacaoService.paraReais(dados.valor, dados.moeda)
        Banca banca = bancaService.travar(corridaId)
        if (banca.estado != EstadoBanca.ABERTA) {
            throw NegocioException.conflito('APOSTAS_ENCERRADAS', 'As apostas desta corrida já foram encerradas.')
        }
        SelecaoAposta selecao = dados.selecao
        List<CavaloBanca> cavalos = selecionar(banca, selecao.numeros)
        ValorMonetario custo = valor.vezes(selecao.combinacoes.size())
        carteiraService.debitar(usuarioId, TipoLancamento.APOSTA, "${selecao.rotulo} em ${banca.nome}", custo)
        if (!selecao.tipo.exotica) {
            cavalos.first().totalApostado += valor.emReais
        }
        Aposta aposta = new Aposta(
                usuario: Usuario.load(usuarioId),
                banca: banca,
                tipo: selecao.tipo,
                selecao: selecao.numeros.join(','),
                box: selecao.box,
                combinacoes: selecao.combinacoes.size(),
                valor: valor.emReais,
                custo: custo.emReais,
        ).save(failOnError: true, flush: true)
        return Apresentador.aposta(aposta)
    }

    @ReadOnly
    Map<String, Object> estimar(Long corridaId, SelecaoAposta selecao) {
        Banca banca = bancaService.buscar(corridaId)
        selecionar(banca, selecao.numeros)
        Map<Integer, Odd> odds = banca.odds
        List<BigDecimal> retornos = selecao.combinacoes.collect { CalculadoraPremios.retorno(selecao.tipo, it, odds) }
        return [combinacoes: retornos.size(), retornoMinimo: retornos.min(), retornoMaximo: retornos.max()]
    }

    @ReadOnly
    List<Map<String, Object>> listar(Long usuarioId) {
        List<Aposta> apostas = Aposta.findAllByUsuario(Usuario.load(usuarioId), [max: LIMITE_LISTA, sort: 'id', order: 'desc'])
        return apostas.collect { Apresentador.aposta(it) }
    }

    @ReadOnly
    List<Long> listarCorridas(Long usuarioId) {
        String consulta = 'select distinct a.banca.corridaId from Aposta a where a.usuario.id = :id'
        return Aposta.executeQuery(consulta, [id: usuarioId]) as List<Long>
    }

    private static List<CavaloBanca> selecionar(Banca banca, List<Integer> numeros) {
        List<CavaloBanca> cavalos = numeros.collect { numero -> banca.cavalos.find { it.numero == numero } }
        if (cavalos.any { it == null }) {
            throw NegocioException.invalido('Um dos cavalos escolhidos não participa desta corrida.')
        }
        return cavalos
    }
}

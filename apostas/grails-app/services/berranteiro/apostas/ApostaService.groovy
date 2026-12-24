package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException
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
        List<CavaloBanca> cavalos = selecionar(banca, dados.selecao)
        carteiraService.debitar(usuarioId, TipoLancamento.APOSTA, "${dados.tipo.rotulo} em ${banca.nome}", valor)
        cavalos.first().totalApostado += valor.emReais
        Aposta aposta = new Aposta(
                usuario: Usuario.load(usuarioId),
                banca: banca,
                tipo: dados.tipo,
                selecao: dados.selecao.join(','),
                valor: valor.emReais,
                custo: valor.emReais,
        ).save(failOnError: true, flush: true)
        return Apresentador.aposta(aposta)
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
            throw NegocioException.invalido('O cavalo escolhido não participa desta corrida.')
        }
        return cavalos
    }
}

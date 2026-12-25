package berranteiro.corridas

import berranteiro.corridas.erro.NegocioException
import berranteiro.corridas.mensageria.PublicadorEventos
import berranteiro.corridas.simulacao.SorteioChegada
import grails.gorm.transactions.ReadOnly
import grails.gorm.transactions.Transactional

import java.time.Instant

class CorridaService {

    static final int LIMITE_LISTA = 100

    PublicadorEventos publicadorEventos
    SorteioChegada sorteioChegada

    @ReadOnly
    List<Map<String, Object>> listar(EstadoCorrida estado, List<Long> ids) {
        if (ids != null && ids.empty) {
            return []
        }
        List<Corrida> corridas = Corrida.createCriteria().list(max: LIMITE_LISTA) {
            if (estado) {
                eq('estado', estado)
            }
            if (ids) {
                'in'('id', ids)
            }
            order('largadaPrevista', 'desc')
        }
        return corridas.collect { Apresentador.corrida(it) }
    }

    @ReadOnly
    Map<String, Object> detalhar(Long id) {
        return Apresentador.corridaDetalhada(buscar(id))
    }

    @Transactional
    Map<String, Object> criar(DadosCorrida dados) {
        List<Cavalo> cavalos = escolherCavalos(dados)
        List<Jockey> jockeys = Jockey.list().shuffled().take(cavalos.size())
        List<BigDecimal> chances = CalculadoraChances.calcular(cavalos)
        Corrida corrida = new Corrida(
                nome: dados.nome,
                local: dados.local,
                distancia: dados.distancia,
                largadaPrevista: dados.largadaPrevista,
        )
        cavalos.eachWithIndex { Cavalo cavalo, int i ->
            corrida.addToParticipantes(new Participante(numero: i + 1, cavalo: cavalo, jockey: jockeys[i], chanceInicial: chances[i]))
        }
        corrida.save(failOnError: true, flush: true)
        publicadorEventos.publicar(PublicadorEventos.CRIADA, corrida.id, eventoCriada(corrida))
        return Apresentador.corridaDetalhada(corrida)
    }

    @Transactional
    Map<String, Object> largar(Long id) {
        Corrida corrida = travar(id)
        if (corrida.estado != EstadoCorrida.AGENDADA) {
            throw NegocioException.conflito('CORRIDA_JA_INICIADA', 'Esta corrida já começou.')
        }
        Map<Integer, BigDecimal> chances = corrida.participantes.collectEntries { [it.numero, it.chanceInicial] }
        List<Integer> ordem = sorteioChegada.sortear(chances)
        corrida.participantes.each { it.ordemChegada = ordem.indexOf(it.numero) + 1 }
        corrida.estado = EstadoCorrida.EM_ANDAMENTO
        corrida.iniciadaEm = Instant.now()
        corrida.save(failOnError: true)
        publicadorEventos.publicar(PublicadorEventos.INICIADA, id, [corridaId: id, iniciadaEm: corrida.iniciadaEm.toString()])
        return Apresentador.corridaDetalhada(corrida)
    }

    @Transactional
    void finalizar(Long id) {
        Corrida corrida = travar(id)
        if (corrida.estado != EstadoCorrida.EM_ANDAMENTO) {
            return
        }
        corrida.participantes.each { registrarResultado(it) }
        corrida.estado = EstadoCorrida.FINALIZADA
        corrida.finalizadaEm = Instant.now()
        corrida.save(failOnError: true)
        List<Integer> ordem = corrida.participantes.sort { it.ordemChegada }*.numero
        publicadorEventos.publicar(PublicadorEventos.FINALIZADA, id, [corridaId: id, ordemChegada: ordem])
    }

    private static void registrarResultado(Participante participante) {
        int vitoria = participante.ordemChegada == 1 ? 1 : 0
        Cavalo cavalo = participante.cavalo
        Jockey jockey = participante.jockey
        cavalo.corridas += 1
        cavalo.vitorias += vitoria
        cavalo.ultimasPosicoes = cavalo.ultimasPosicoesCom(participante.ordemChegada)
        jockey.corridas += 1
        jockey.vitorias += vitoria
    }

    private static Corrida travar(Long id) {
        Corrida corrida = id ? Corrida.lock(id) : null
        if (!corrida) {
            throw NegocioException.naoEncontrado('Corrida não encontrada.')
        }
        return corrida
    }

    Corrida buscar(Long id) {
        Corrida corrida = id ? Corrida.get(id) : null
        if (!corrida) {
            throw NegocioException.naoEncontrado('Corrida não encontrada.')
        }
        return corrida
    }

    private static List<Cavalo> escolherCavalos(DadosCorrida dados) {
        if (!dados.cavaloIds) {
            return Cavalo.list().shuffled().take(dados.quantidade)
        }
        List<Cavalo> cavalos = Cavalo.getAll(dados.cavaloIds)
        if (cavalos.any { it == null }) {
            throw NegocioException.invalido('Um dos cavalos não existe.')
        }
        return cavalos
    }

    private static Map<String, Object> eventoCriada(Corrida corrida) {
        return [
                corridaId      : corrida.id,
                nome           : corrida.nome,
                largadaPrevista: corrida.largadaPrevista.toString(),
                participantes  : corrida.participantes.sort { it.numero }.collect {
                    [numero: it.numero, cavalo: it.cavalo.nome, chanceInicial: it.chanceInicial]
                },
        ]
    }
}

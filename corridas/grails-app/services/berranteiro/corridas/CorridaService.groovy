package berranteiro.corridas

import berranteiro.corridas.erro.NegocioException
import berranteiro.corridas.mensageria.PublicadorEventos
import grails.gorm.transactions.ReadOnly
import grails.gorm.transactions.Transactional

class CorridaService {

    static final int LIMITE_LISTA = 100

    PublicadorEventos publicadorEventos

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

    private static Corrida buscar(Long id) {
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

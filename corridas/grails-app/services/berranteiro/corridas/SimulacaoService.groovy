package berranteiro.corridas

import berranteiro.corridas.simulacao.Percurso
import berranteiro.corridas.simulacao.TransmissorCorridas
import grails.gorm.transactions.ReadOnly

import java.math.RoundingMode
import java.time.Duration
import java.time.Instant

class SimulacaoService {

    CorridaService corridaService
    TransmissorCorridas transmissorCorridas

    void avancar() {
        idsEmAndamento().each { Long id ->
            if (terminou(id)) {
                corridaService.finalizar(id)
                transmissorCorridas.transmitir(id, quadro(id))
                transmissorCorridas.encerrar(id)
            } else {
                transmissorCorridas.transmitir(id, quadro(id))
            }
        }
    }

    @ReadOnly
    List<Long> idsEmAndamento() {
        return Corrida.findAllByEstado(EstadoCorrida.EM_ANDAMENTO)*.id
    }

    @ReadOnly
    boolean terminou(Long id) {
        Corrida corrida = Corrida.get(id)
        return decorrido(corrida) >= percurso(corrida).duracaoMs
    }

    @ReadOnly
    Map<String, Object> quadro(Long id) {
        Corrida corrida = corridaService.buscar(id)
        List<Participante> participantes = corrida.participantes.sort { it.numero }
        if (corrida.estado == EstadoCorrida.AGENDADA) {
            return montarQuadro(corrida, participantes, [:], [])
        }
        Percurso percurso = percurso(corrida)
        long decorrido = corrida.estado == EstadoCorrida.FINALIZADA ? percurso.duracaoMs : decorrido(corrida)
        return montarQuadro(corrida, participantes, percurso.progressoEm(decorrido), percurso.classificacaoEm(decorrido))
    }

    private static Map<String, Object> montarQuadro(Corrida corrida, List<Participante> participantes,
                                                    Map<Integer, Double> progresso, List<Integer> classificacao) {
        return [
                corridaId: corrida.id,
                estado   : corrida.estado.name(),
                cavalos  : participantes.collect {
                    [
                            numero   : it.numero,
                            nome     : it.cavalo.nome,
                            progresso: (progresso[it.numero] ?: 0d).toBigDecimal().setScale(2, RoundingMode.HALF_UP),
                            posicao  : classificacao ? classificacao.indexOf(it.numero) + 1 : null,
                    ]
                },
        ]
    }

    private static long decorrido(Corrida corrida) {
        return Duration.between(corrida.iniciadaEm, Instant.now()).toMillis()
    }

    private static Percurso percurso(Corrida corrida) {
        return new Percurso(corrida.id, corrida.participantes.sort { it.ordemChegada }*.numero)
    }
}

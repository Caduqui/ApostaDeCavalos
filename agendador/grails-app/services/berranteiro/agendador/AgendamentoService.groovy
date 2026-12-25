package berranteiro.agendador

import berranteiro.agendador.mensageria.PublicadorLargadas
import grails.gorm.transactions.ReadOnly
import grails.gorm.transactions.Transactional

import java.time.Instant

class AgendamentoService {

    static final int LIMITE_LISTA = 100

    PublicadorLargadas publicadorLargadas

    @ReadOnly
    List<Map<String, Object>> listar() {
        return Agendamento.list(max: LIMITE_LISTA, sort: 'largadaPrevista', order: 'desc').collect {
            [corridaId: it.corridaId, nome: it.nome, largadaPrevista: it.largadaPrevista.toString(), estado: it.estado.name()]
        }
    }

    @Transactional
    void agendar(Long corridaId, String nome, Instant largadaPrevista) {
        if (!Agendamento.countByCorridaId(corridaId)) {
            new Agendamento(corridaId: corridaId, nome: nome, largadaPrevista: largadaPrevista).save(failOnError: true)
        }
    }

    @Transactional
    void cancelar(Long corridaId) {
        Agendamento agendamento = Agendamento.findByCorridaIdAndEstado(corridaId, EstadoAgendamento.PENDENTE)
        if (agendamento) {
            agendamento.estado = EstadoAgendamento.CANCELADO
            agendamento.save(failOnError: true)
        }
    }

    @Transactional
    void dispararVencidos() {
        Agendamento.findAllByEstadoAndLargadaPrevistaLessThanEquals(EstadoAgendamento.PENDENTE, Instant.now()).each {
            publicadorLargadas.solicitar(it.corridaId)
            it.estado = EstadoAgendamento.DISPARADO
            it.save(failOnError: true)
        }
    }
}

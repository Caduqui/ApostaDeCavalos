package berranteiro.agendador

import berranteiro.agendador.mensageria.PublicadorLargadas
import grails.test.hibernate.HibernateSpec
import grails.testing.services.ServiceUnitTest

import java.time.Instant

class AgendamentoServiceSpec extends HibernateSpec implements ServiceUnitTest<AgendamentoService> {

    PublicadorLargadas publicador = Mock()

    List<Class> getDomainClasses() {
        return [Agendamento]
    }

    void setup() {
        service.publicadorLargadas = publicador
    }

    void 'dispara uma única vez só o que venceu'() {
        given:
        agendar(1, -5)
        agendar(2, 600)

        when:
        2.times {
            service.dispararVencidos()
            limparSessao()
        }

        then:
        1 * publicador.solicitar(1)
        0 * publicador.solicitar(2)
        service.listar()*.estado == ['PENDENTE', 'DISPARADO']
    }

    void 'não dispara corrida que já começou manualmente'() {
        given:
        agendar(1, -5)

        when:
        service.cancelar(1)
        limparSessao()
        service.dispararVencidos()

        then:
        0 * publicador.solicitar(_)
        service.listar()*.estado == ['CANCELADO']
    }

    void 'ignora evento repetido e cancelamento desconhecido'() {
        when:
        agendar(1, 60)
        agendar(1, 60)
        service.cancelar(99)

        then:
        Agendamento.count() == 1
    }

    void 'mantém pendente se a publicação falhar'() {
        given:
        agendar(1, -5)
        publicador.solicitar(1) >> { throw new IllegalStateException('Kafka fora do ar') }

        when:
        service.dispararVencidos()

        then:
        thrown(IllegalStateException)
        Agendamento.findByCorridaId(1).estado == EstadoAgendamento.PENDENTE
    }

    private void agendar(Long corridaId, int segundos) {
        service.agendar(corridaId, "Corrida ${corridaId}", Instant.now().plusSeconds(segundos))
        limparSessao()
    }

    private static void limparSessao() {
        Agendamento.withSession { it.flush(); it.clear() }
    }
}

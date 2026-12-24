package berranteiro.corridas

import berranteiro.corridas.mensageria.PublicadorEventos
import berranteiro.corridas.simulacao.SorteioChegada
import berranteiro.corridas.simulacao.TransmissorCorridas
import grails.test.hibernate.HibernateSpec
import grails.testing.services.ServiceUnitTest

import java.time.Instant

class SimulacaoServiceSpec extends HibernateSpec implements ServiceUnitTest<SimulacaoService> {

    TransmissorCorridas transmissor = Mock()
    Long id

    List<Class> getDomainClasses() {
        return [Cavalo, Jockey, Corrida, Participante]
    }

    void setup() {
        Fabrica.gravarElenco()
        service.corridaService = new CorridaService(
                publicadorEventos: Stub(PublicadorEventos),
                sorteioChegada: new SorteioChegada(new Random(1)),
        )
        service.transmissorCorridas = transmissor
        id = service.corridaService.criar(new DadosCorrida(Fabrica.corpoCorrida())).id
    }

    void 'antes da largada todos estão parados e sem posição'() {
        when:
        Map quadro = service.quadro(id)

        then:
        quadro.estado == 'AGENDADA'
        quadro.cavalos.every { it.progresso == 0 && it.posicao == null }
    }

    void 'transmite o quadro enquanto a corrida está em andamento'() {
        given:
        largar()

        when:
        service.avancar()

        then:
        1 * transmissor.transmitir(id, { it.estado == 'EM_ANDAMENTO' })
        0 * transmissor.encerrar(_)
    }

    void 'finaliza e encerra a transmissão quando todos chegam'() {
        given:
        largar(Instant.now().minusSeconds(60))

        when:
        service.avancar()

        then:
        1 * transmissor.transmitir(id, { it.estado == 'FINALIZADA' && it.cavalos.every { c -> c.progresso == 100 } })
        1 * transmissor.encerrar(id)
        Corrida.get(id).estado == EstadoCorrida.FINALIZADA
    }

    private void largar(Instant inicio = Instant.now()) {
        service.corridaService.largar(id)
        Corrida corrida = Corrida.get(id)
        corrida.iniciadaEm = inicio
        corrida.save(flush: true, failOnError: true)
    }
}

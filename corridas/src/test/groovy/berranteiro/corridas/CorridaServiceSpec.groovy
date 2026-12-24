package berranteiro.corridas

import berranteiro.corridas.erro.NegocioException
import berranteiro.corridas.mensageria.PublicadorEventos
import berranteiro.corridas.simulacao.SorteioChegada
import grails.test.hibernate.HibernateSpec
import grails.testing.services.ServiceUnitTest

class CorridaServiceSpec extends HibernateSpec implements ServiceUnitTest<CorridaService> {

    PublicadorEventos publicador = Mock()

    List<Class> getDomainClasses() {
        return [Cavalo, Jockey, Corrida, Participante]
    }

    void setup() {
        service.publicadorEventos = publicador
        service.sorteioChegada = new SorteioChegada(new Random(1))
        Fabrica.gravarElenco()
    }

    void 'cria corrida com jockeys diferentes, chances somando 1 e publica o evento'() {
        when:
        Map corrida = service.criar(new DadosCorrida(Fabrica.corpoCorrida(quantidade: 7)))

        then:
        corrida.participantes.size() == 7
        corrida.participantes*.jockey*.id.toUnique().size() == 7
        corrida.participantes*.chanceInicial.sum() == 1
        1 * publicador.publicar('corridas.criada', _ as Long, { it.participantes.size() == 7 })
    }

    void 'usa os cavalos escolhidos'() {
        given:
        List<Long> ids = Cavalo.list(max: 6)*.id

        when:
        Map corrida = service.criar(new DadosCorrida(Fabrica.corpoCorrida(cavaloIds: ids*.toInteger())))

        then:
        corrida.participantes*.cavalo*.id == ids
    }

    void 'filtra por estado e por ids'() {
        given:
        Long id = service.criar(new DadosCorrida(Fabrica.corpoCorrida())).id
        service.criar(new DadosCorrida(Fabrica.corpoCorrida()))

        expect:
        service.listar(null, null).size() == 2
        service.listar(EstadoCorrida.FINALIZADA, null).empty
        service.listar(null, [id])*.id == [id]
        service.listar(null, []).empty
    }

    void 'responde 404 para corrida inexistente'() {
        when:
        service.detalhar(999)

        then:
        NegocioException e = thrown()
        e.status == 404
    }

    void 'larga uma única vez e esconde a ordem até o fim'() {
        given:
        Long id = service.criar(new DadosCorrida(Fabrica.corpoCorrida())).id

        when:
        Map corrida = service.largar(id)

        then:
        corrida.estado == 'EM_ANDAMENTO'
        corrida.participantes*.posicaoFinal.every { it == null }
        1 * publicador.publicar('corridas.iniciada', id, _)

        when:
        service.largar(id)

        then:
        NegocioException e = thrown()
        e.status == 409
    }

    void 'finaliza uma única vez, publica a ordem e atualiza as estatísticas'() {
        given:
        Long id = service.criar(new DadosCorrida(Fabrica.corpoCorrida())).id
        service.largar(id)

        when:
        service.finalizar(id)
        service.finalizar(id)
        Corrida.withSession { it.flush(); it.clear() }

        then:
        1 * publicador.publicar('corridas.finalizada', id, { it.ordemChegada.toSorted() == (1..8).toList() })
        Map corrida = service.detalhar(id)
        corrida.participantes*.posicaoFinal.toSorted() == (1..8).toList()
        corrida.participantes*.cavalo*.corridas.every { it == 11 }
        corrida.participantes*.jockey*.corridas.every { it == 11 }
        corrida.participantes.every { Cavalo.get(it.cavalo.id).ultimasPosicoes == "${it.posicaoFinal},1,2,3" }
    }
}

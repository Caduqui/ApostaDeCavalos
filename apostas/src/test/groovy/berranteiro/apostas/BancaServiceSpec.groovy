package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException
import berranteiro.apostas.odds.CalculadoraOdds
import grails.test.hibernate.HibernateSpec
import grails.testing.services.ServiceUnitTest

import java.time.Instant

class BancaServiceSpec extends HibernateSpec implements ServiceUnitTest<BancaService> {

    List<Class> getDomainClasses() {
        return [TabelaOdds, LinhaOdds, Banca, CavaloBanca]
    }

    void setup() {
        Fabrica.gravarTabela()
        service.abrir(Fabrica.eventoCriada())
        Banca.withSession { it.flush() }
    }

    void 'participação de #participacao cai na linha #odd'() {
        expect:
        CalculadoraOdds.calcular(participacao, Fabrica.LINHAS).toString() == odd

        where:
        participacao | odd
        0.95         | '1-5'
        0.40         | '1-1'
        0.17         | '2-1'
        0.14         | '5-1'
        0.07         | '10-1'
        0.001        | '50-1'
    }

    void 'abre a banca uma vez, com favorito e azarão'() {
        when:
        service.abrir(Fabrica.eventoCriada())
        Map banca = service.consultar(1)

        then:
        Banca.count() == 1
        banca.total == 10_000
        banca.favorito == 1
        banca.azarao == 6
        banca.cavalos[2].odd == '5-1'
        banca.cavalos[2].premio == 12
    }

    void 'mais apostas em um cavalo reduzem o prêmio dele e aumentam o dos outros'() {
        given:
        Banca.findByCorridaId(1).cavalos.find { it.numero == 3 }.totalApostado = 10_000

        when:
        Map banca = service.consultar(1)

        then:
        banca.cavalos[2].odd == '1-5'
        banca.cavalos[0].odd == '2-1'
        banca.favorito == 3
    }

    void 'congela as odds na largada'() {
        given:
        service.fechar(1, Instant.now())
        Banca.withSession { it.flush(); it.clear() }
        Banca banca = Banca.findByCorridaId(1)
        banca.cavalos.find { it.numero == 3 }.totalApostado = 10_000

        expect:
        service.consultar(1).estado == 'FECHADA'
        service.consultar(1).cavalos[2].odd == '5-1'
    }

    void 'responde 404 sem banca'() {
        when:
        service.consultar(99)

        then:
        NegocioException e = thrown()
        e.status == 404
    }
}

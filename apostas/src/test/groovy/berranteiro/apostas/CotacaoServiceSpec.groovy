package berranteiro.apostas

import berranteiro.apostas.cotacao.ClienteCotacao
import berranteiro.apostas.erro.NegocioException
import grails.testing.services.ServiceUnitTest
import spock.lang.Specification

import java.time.Instant

class CotacaoServiceSpec extends Specification implements ServiceUnitTest<CotacaoService> {

    ClienteCotacao cliente = Mock()

    void setup() {
        service.clienteCotacao = cliente
    }

    void 'converte entre moedas consultando a API uma vez'() {
        when:
        Map paraDolar = service.converter(60.0, Moeda.BRL, Moeda.USD)
        Map paraEuro = service.converter(12.0, Moeda.USD, Moeda.EUR)

        then:
        1 * cliente.buscar() >> [(Moeda.USD): 5.0, (Moeda.EUR): 6.0]
        paraDolar.resultado == 12
        paraEuro.resultado == 10
    }

    void 'mantém a última cotação se a API cair'() {
        given:
        cliente.buscar() >> [(Moeda.USD): 5.0, (Moeda.EUR): 6.0] >> { throw new IOException('fora do ar') }
        service.cotar(Moeda.USD)
        service.@consultadaEm = Instant.EPOCH

        expect:
        service.cotar(Moeda.USD) == 5
    }

    void 'sem nenhuma cotação aceita só real'() {
        given:
        cliente.buscar() >> { throw new IOException('fora do ar') }

        expect:
        service.cotar(Moeda.BRL) == 1

        when:
        service.cotar(Moeda.USD)

        then:
        NegocioException e = thrown()
        e.status == 503
    }

    void 'lê o valor de compra da resposta'() {
        expect:
        ClienteCotacao.converter('{"USDBRL":{"bid":"5.64"},"EURBRL":{"bid":"6.04"}}') == [(Moeda.USD): 5.64, (Moeda.EUR): 6.04]
    }
}

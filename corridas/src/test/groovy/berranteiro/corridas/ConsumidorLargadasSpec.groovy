package berranteiro.corridas

import berranteiro.corridas.erro.NegocioException
import berranteiro.corridas.mensageria.ConsumidorLargadas
import spock.lang.Specification

class ConsumidorLargadasSpec extends Specification {

    CorridaService corridas = Mock()
    ConsumidorLargadas consumidor = new ConsumidorLargadas(corridaService: corridas)

    void 'larga a corrida pedida e ignora a que já começou'() {
        when:
        2.times { consumidor.solicitada('{"corridaId":7}') }

        then:
        2 * corridas.largar(7) >> [:] >> { throw NegocioException.conflito('CORRIDA_JA_INICIADA', 'Já começou.') }
    }
}

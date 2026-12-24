package berranteiro.agendador

import berranteiro.agendador.erro.NegocioException
import grails.testing.web.controllers.ControllerUnitTest
import spock.lang.Specification

class ErroControllerSpec extends Specification implements ControllerUnitTest<ErroController> {

    void 'responde #status com o código #codigo'() {
        when:
        controller."$acao"()

        then:
        response.status == status
        response.json.codigo == codigo

        where:
        acao                 | status | codigo
        'naoEncontrado'      | 404    | 'RECURSO_NAO_ENCONTRADO'
        'metodoNaoPermitido' | 405    | 'METODO_NAO_PERMITIDO'
        'inesperado'         | 500    | 'ERRO_INESPERADO'
    }

    void 'usa o status e a mensagem da exceção de negócio'() {
        when:
        controller.tratar(NegocioException.conflito('CORRIDA_INICIADA', 'A corrida já começou.'))

        then:
        response.status == 409
        response.json.codigo == 'CORRIDA_INICIADA'
        response.json.mensagem == 'A corrida já começou.'
    }

    void 'recusa corpo que não é um objeto JSON'() {
        given:
        request.content = corpo.bytes

        when:
        controller.lerCorpo()

        then:
        NegocioException e = thrown()
        e.status == 400

        where:
        corpo << ['[1]', '{quebrado', 'null']
    }
}

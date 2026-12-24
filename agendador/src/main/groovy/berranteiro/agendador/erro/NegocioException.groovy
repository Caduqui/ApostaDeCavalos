package berranteiro.agendador.erro

import groovy.transform.CompileStatic

@CompileStatic
class NegocioException extends RuntimeException {

    final int status
    final String codigo

    NegocioException(int status, String codigo, String mensagem) {
        super(mensagem)
        this.status = status
        this.codigo = codigo
    }

    static NegocioException invalido(String mensagem) {
        return new NegocioException(400, 'DADOS_INVALIDOS', mensagem)
    }

    static NegocioException naoEncontrado(String mensagem) {
        return new NegocioException(404, 'RECURSO_NAO_ENCONTRADO', mensagem)
    }

    static NegocioException conflito(String codigo, String mensagem) {
        return new NegocioException(409, codigo, mensagem)
    }
}

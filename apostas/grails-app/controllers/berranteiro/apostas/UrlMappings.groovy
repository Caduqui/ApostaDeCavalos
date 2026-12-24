package berranteiro.apostas

class UrlMappings {

    static mappings = {
        post '/usuarios'(controller: 'usuario', action: 'cadastrar')
        post '/sessoes'(controller: 'usuario', action: 'entrar')

        get '/swagger-ui'(controller: 'swagger', action: 'index')
        get '/openapi.yaml'(controller: 'swagger', action: 'especificacao')

        '404'(controller: 'erro', action: 'naoEncontrado')
        '405'(controller: 'erro', action: 'metodoNaoPermitido')
        '500'(controller: 'erro', action: 'inesperado')
    }
}

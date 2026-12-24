package berranteiro.corridas

class UrlMappings {

    static mappings = {
        get '/cavalos'(controller: 'cavalo', action: 'listar')
        get '/jockeys'(controller: 'jockey', action: 'listar')
        get '/corridas'(controller: 'corrida', action: 'listar')
        get "/corridas/$id"(controller: 'corrida', action: 'detalhar')
        post '/corridas'(controller: 'corrida', action: 'criar')
        post "/corridas/$id/largada"(controller: 'corrida', action: 'largar')
        get "/corridas/$id/ao-vivo"(controller: 'corrida', action: 'acompanhar')

        get '/swagger-ui'(controller: 'swagger', action: 'index')
        get '/openapi.yaml'(controller: 'swagger', action: 'especificacao')

        '404'(controller: 'erro', action: 'naoEncontrado')
        '405'(controller: 'erro', action: 'metodoNaoPermitido')
        '500'(controller: 'erro', action: 'inesperado')
    }
}

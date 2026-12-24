package berranteiro.apostas

class UrlMappings {

    static mappings = {
        post '/usuarios'(controller: 'usuario', action: 'cadastrar')
        post '/sessoes'(controller: 'usuario', action: 'entrar')
        get '/carteira'(controller: 'carteira', action: 'consultar')
        get '/carteira/extrato'(controller: 'carteira', action: 'extrato')
        post '/carteira/depositos'(controller: 'carteira', action: 'depositar')
        get '/cotacoes'(controller: 'cotacao', action: 'consultar')
        get '/conversoes'(controller: 'cotacao', action: 'converter')
        get "/corridas/$corridaId/odds"(controller: 'banca', action: 'consultar')
        post "/corridas/$corridaId/apostas"(controller: 'aposta', action: 'registrar')
        get '/apostas'(controller: 'aposta', action: 'listar')
        get '/apostas/corridas'(controller: 'aposta', action: 'listarCorridas')
        get '/notificacoes'(controller: 'notificacao', action: 'listar')
        post '/notificacoes/lidas'(controller: 'notificacao', action: 'marcarLidas')

        get '/swagger-ui'(controller: 'swagger', action: 'index')
        get '/openapi.yaml'(controller: 'swagger', action: 'especificacao')

        '404'(controller: 'erro', action: 'naoEncontrado')
        '405'(controller: 'erro', action: 'metodoNaoPermitido')
        '500'(controller: 'erro', action: 'inesperado')
    }
}

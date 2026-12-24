package berranteiro.agendador

class SwaggerController {

    private static final String BASE = '/webjars/swagger-ui/5.17.14'

    def index() {
        render(contentType: 'text/html', encoding: 'UTF-8', text: """<!doctype html>
<html lang="pt-BR">
<head>
<title>API</title>
<link rel="stylesheet" href="${BASE}/swagger-ui.css">
</head>
<body>
<div id="swagger"></div>
<script src="${BASE}/swagger-ui-bundle.js"></script>
<script>SwaggerUIBundle({ url: '/openapi.yaml', dom_id: '#swagger' })</script>
</body>
</html>""")
    }

    def especificacao() {
        String texto = getClass().getResourceAsStream('/public/openapi.yaml').getText('UTF-8')
        render(contentType: 'application/yaml', encoding: 'UTF-8', text: texto)
    }
}

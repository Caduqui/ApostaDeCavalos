package berranteiro.apostas

import berranteiro.apostas.erro.RespostaJson

class UsuarioController implements RespostaJson {

    UsuarioService usuarioService

    def cadastrar() {
        Map dados = lerCorpo()
        responder(usuarioService.cadastrar(dados.nome, dados.email, dados.senha), 201)
    }

    def entrar() {
        Map dados = lerCorpo()
        responder(usuarioService.entrar(dados.email, dados.senha))
    }
}

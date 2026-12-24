package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException
import berranteiro.apostas.seguranca.EmissorToken
import berranteiro.apostas.seguranca.ValidadorToken
import grails.test.hibernate.HibernateSpec
import grails.testing.services.ServiceUnitTest
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder

class UsuarioServiceSpec extends HibernateSpec implements ServiceUnitTest<UsuarioService> {

    static final String SEGREDO = 'segredo-de-teste-com-mais-de-32-bytes'

    List<Class> getDomainClasses() {
        return [Usuario, Carteira]
    }

    void setup() {
        service.codificadorSenha = new BCryptPasswordEncoder(4)
        service.emissorToken = new EmissorToken(SEGREDO)
    }

    void 'cadastra com senha codificada e devolve um token válido'() {
        when:
        Map sessao = service.cadastrar(' Ana ', 'Ana@Teste.com ', 'senha-forte')

        then:
        sessao.usuario.nome == 'Ana'
        sessao.usuario.email == 'ana@teste.com'
        new ValidadorToken(SEGREDO).usuarioId("Bearer ${sessao.token}") == sessao.usuario.id
        Usuario.get(sessao.usuario.id).senhaHash != 'senha-forte'
        Carteira.list()*.saldo == [0]
    }

    void 'entra com a senha certa e recusa o resto'() {
        given:
        service.cadastrar('Ana', 'ana@teste.com', 'senha-forte')

        expect:
        service.entrar('ANA@teste.com', 'senha-forte').token

        when:
        service.entrar(email, senha)

        then:
        NegocioException e = thrown()
        e.status == 401

        where:
        email           | senha
        'ana@teste.com' | 'errada'
        'ana@teste.com' | null
        'bia@teste.com' | 'senha-forte'
        null            | null
    }

    void 'recusa e-mail repetido'() {
        given:
        service.cadastrar('Ana', 'ana@teste.com', 'senha-forte')

        when:
        service.cadastrar('Outra', 'ANA@teste.com', 'senha-forte')

        then:
        NegocioException e = thrown()
        e.codigo == 'EMAIL_EM_USO'
    }

    void 'recusa cadastro inválido: #nome, #email, #senha'() {
        when:
        service.cadastrar(nome, email, senha)

        then:
        NegocioException e = thrown()
        e.status == 400

        where:
        nome  | email           | senha
        ''    | 'ana@teste.com' | 'senha-forte'
        'Ana' | 'ana'           | 'senha-forte'
        'Ana' | null            | 'senha-forte'
        'Ana' | 'ana@teste.com' | 'curta'
        'Ana' | 'ana@teste.com' | 12345678
        'Ana' | 'ana@teste.com' | 'x' * 73
    }
}

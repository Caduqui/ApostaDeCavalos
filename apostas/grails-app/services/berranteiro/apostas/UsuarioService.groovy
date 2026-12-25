package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException
import berranteiro.apostas.seguranca.EmissorToken
import grails.gorm.transactions.ReadOnly
import grails.gorm.transactions.Transactional
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.security.crypto.password.PasswordEncoder

import java.nio.charset.StandardCharsets

class UsuarioService {

    static final int TAMANHO_MINIMO_SENHA = 8
    static final int LIMITE_BYTES_SENHA = 72

    PasswordEncoder codificadorSenha
    EmissorToken emissorToken

    @Lazy
    private String hashInexistente = codificadorSenha.encode(UUID.randomUUID().toString())

    @Transactional
    Map<String, Object> cadastrar(Object nome, Object email, Object senha) {
        validarSenha(senha)
        Usuario usuario = new Usuario(
                nome: nome?.toString()?.trim(),
                email: normalizar(email),
                senhaHash: codificadorSenha.encode(senha as String),
        )
        if (!usuario.validate(['nome', 'senhaHash']) || !emailValido(usuario)) {
            throw NegocioException.invalido('Informe um nome e um e-mail válido.')
        }
        gravar(usuario)
        return abrirSessao(usuario)
    }

    @ReadOnly
    Map<String, Object> entrar(Object email, Object senha) {
        Usuario usuario = Usuario.findByEmail(normalizar(email))
        boolean confere = codificadorSenha.matches(senha?.toString() ?: '', usuario?.senhaHash ?: hashInexistente)
        if (!usuario || !confere) {
            throw new NegocioException(401, 'CREDENCIAIS_INVALIDAS', 'E-mail ou senha incorretos.')
        }
        return abrirSessao(usuario)
    }

    private Map<String, Object> abrirSessao(Usuario usuario) {
        return [token: emissorToken.emitir(usuario.id), usuario: [id: usuario.id, nome: usuario.nome, email: usuario.email]]
    }

    private static void gravar(Usuario usuario) {
        if (Usuario.countByEmail(usuario.email)) {
            throw emailEmUso()
        }
        try {
            usuario.save(failOnError: true, flush: true)
            new Carteira(usuario: usuario).save(failOnError: true)
        } catch (DataIntegrityViolationException ignored) {
            throw emailEmUso()
        }
    }

    private static NegocioException emailEmUso() {
        return NegocioException.conflito('EMAIL_EM_USO', 'Já existe uma conta com este e-mail.')
    }

    private static boolean emailValido(Usuario usuario) {
        usuario.validate(['email'])
        return !usuario.errors.getFieldErrors('email').any { it.code != 'unique' }
    }

    private static void validarSenha(Object senha) {
        boolean valida = senha instanceof String && senha.size() >= TAMANHO_MINIMO_SENHA &&
                senha.getBytes(StandardCharsets.UTF_8).length <= LIMITE_BYTES_SENHA
        if (!valida) {
            throw NegocioException.invalido("A senha deve ter de ${TAMANHO_MINIMO_SENHA} a ${LIMITE_BYTES_SENHA} caracteres.")
        }
    }

    private static String normalizar(Object email) {
        return email?.toString()?.trim()?.toLowerCase(Locale.ROOT)
    }
}

package spring

import berranteiro.apostas.seguranca.EmissorToken
import berranteiro.apostas.seguranca.ValidadorToken
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder

beans = {
    codificadorSenha(BCryptPasswordEncoder)
    emissorToken(EmissorToken, '${jwt.segredo}')
    validadorToken(ValidadorToken, '${jwt.segredo}')
}

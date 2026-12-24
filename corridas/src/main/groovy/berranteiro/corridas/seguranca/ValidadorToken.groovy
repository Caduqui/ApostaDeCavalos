package berranteiro.corridas.seguranca

import com.nimbusds.jose.JOSEException
import com.nimbusds.jose.JWSAlgorithm
import com.nimbusds.jose.crypto.MACVerifier
import com.nimbusds.jwt.SignedJWT
import groovy.transform.CompileStatic

import java.nio.charset.StandardCharsets
import java.text.ParseException

@CompileStatic
class ValidadorToken {

    private static final String PREFIXO = 'Bearer '

    private final MACVerifier verificador

    ValidadorToken(String segredo) {
        verificador = new MACVerifier(segredo.getBytes(StandardCharsets.UTF_8))
    }

    Long usuarioId(String cabecalho) {
        if (!cabecalho?.startsWith(PREFIXO)) {
            return null
        }
        try {
            SignedJWT token = SignedJWT.parse(cabecalho.substring(PREFIXO.length()))
            Date expiracao = token.JWTClaimsSet.expirationTime
            boolean valido = token.header.algorithm == JWSAlgorithm.HS256 && token.verify(verificador) && expiracao?.after(new Date())
            return valido ? token.JWTClaimsSet.subject.toLong() : null
        } catch (ParseException | JOSEException | NumberFormatException ignored) {
            return null
        }
    }
}

package berranteiro.apostas.seguranca

import com.nimbusds.jose.JWSAlgorithm
import com.nimbusds.jose.JWSHeader
import com.nimbusds.jose.crypto.MACSigner
import com.nimbusds.jwt.JWTClaimsSet
import com.nimbusds.jwt.SignedJWT
import groovy.transform.CompileStatic

import java.nio.charset.StandardCharsets
import java.time.Duration
import java.time.Instant

@CompileStatic
class EmissorToken {

    private static final Duration VALIDADE = Duration.ofHours(8)

    private final MACSigner assinador

    EmissorToken(String segredo) {
        assinador = new MACSigner(segredo.getBytes(StandardCharsets.UTF_8))
    }

    String emitir(Long usuarioId) {
        JWTClaimsSet dados = new JWTClaimsSet.Builder()
                .subject(usuarioId.toString())
                .expirationTime(Date.from(Instant.now() + VALIDADE))
                .build()
        SignedJWT token = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), dados)
        token.sign(assinador)
        return token.serialize()
    }
}

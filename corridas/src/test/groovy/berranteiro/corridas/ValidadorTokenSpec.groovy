package berranteiro.corridas

import berranteiro.corridas.seguranca.ValidadorToken
import com.nimbusds.jose.JWSAlgorithm
import com.nimbusds.jose.JWSHeader
import com.nimbusds.jose.crypto.MACSigner
import com.nimbusds.jwt.JWTClaimsSet
import com.nimbusds.jwt.SignedJWT
import spock.lang.Specification

class ValidadorTokenSpec extends Specification {

    static final String SEGREDO = 'segredo-de-teste-com-mais-de-32-bytes'

    ValidadorToken validador = new ValidadorToken(SEGREDO)

    void 'aceita token assinado e dentro da validade'() {
        expect:
        validador.usuarioId('Bearer ' + gerar(SEGREDO, 60)) == 7
    }

    void 'recusa cabeçalho ausente, token inválido, vencido ou com outra assinatura'() {
        expect:
        validador.usuarioId(cabecalho) == null

        where:
        cabecalho << [
                null, '', 'Basic abc', 'Bearer abc', 'Bearer ' + gerar(SEGREDO, -60),
                'Bearer ' + gerar('outro-segredo-de-teste-com-32-bytes!!', 60),
        ]
    }

    static String gerar(String segredo, int segundos) {
        Date expiracao = new Date(System.currentTimeMillis() + segundos * 1000)
        JWTClaimsSet dados = new JWTClaimsSet.Builder().subject('7').expirationTime(expiracao).build()
        SignedJWT token = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), dados)
        token.sign(new MACSigner(segredo))
        return token.serialize()
    }
}

package berranteiro.corridas

import berranteiro.corridas.erro.NegocioException

import java.time.Instant
import java.time.OffsetDateTime
import java.time.format.DateTimeParseException

class DadosCorrida {

    static final int MINIMO_CAVALOS = 6
    static final int MAXIMO_CAVALOS = 10
    static final int QUANTIDADE_PADRAO = 8

    private static final int TAMANHO_TEXTO = 120
    private static final IntRange DISTANCIAS = 800..4000

    final String nome
    final String local
    final int distancia
    final Instant largadaPrevista
    final List<Long> cavaloIds
    final int quantidade

    DadosCorrida(Map corpo) {
        nome = texto(corpo.nome, 'nome')
        local = texto(corpo.local, 'local')
        distancia = inteiro(corpo.distancia, DISTANCIAS, "A distância deve ficar entre ${DISTANCIAS.from} e ${DISTANCIAS.to} metros.")
        largadaPrevista = largada(corpo.largadaPrevista)
        cavaloIds = cavalos(corpo.cavaloIds)
        quantidade = cavaloIds ? cavaloIds.size() : quantidadePedida(corpo.quantidade)
        validarQuantidade(quantidade)
    }

    private static int quantidadePedida(Object valor) {
        return valor == null ? QUANTIDADE_PADRAO : validarQuantidade(valor)
    }

    private static int validarQuantidade(Object valor) {
        return inteiro(valor, MINIMO_CAVALOS..MAXIMO_CAVALOS, "Escolha de ${MINIMO_CAVALOS} a ${MAXIMO_CAVALOS} cavalos.")
    }

    private static String texto(Object valor, String campo) {
        String limpo = valor?.toString()?.trim()
        if (!limpo || limpo.size() > TAMANHO_TEXTO) {
            throw NegocioException.invalido("Informe o ${campo} com até ${TAMANHO_TEXTO} caracteres.")
        }
        return limpo
    }

    private static int inteiro(Object valor, IntRange faixa, String mensagem) {
        if (!(valor instanceof Integer) || !faixa.containsWithinBounds(valor)) {
            throw NegocioException.invalido(mensagem)
        }
        return valor
    }

    private static Instant largada(Object valor) {
        try {
            Instant instante = OffsetDateTime.parse(valor?.toString() ?: '').toInstant()
            if (instante > Instant.now()) {
                return instante
            }
        } catch (DateTimeParseException ignored) {
            throw NegocioException.invalido('Informe a data e a hora da largada.')
        }
        throw NegocioException.invalido('A largada deve ser no futuro.')
    }

    private static List<Long> cavalos(Object valor) {
        if (valor == null) {
            return []
        }
        if (!(valor instanceof List) || !valor.every { it instanceof Integer } || valor.toUnique().size() != valor.size()) {
            throw NegocioException.invalido('A lista de cavalos é inválida ou tem repetidos.')
        }
        return valor*.toLong()
    }
}

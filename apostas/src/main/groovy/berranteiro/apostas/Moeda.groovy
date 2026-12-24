package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException

enum Moeda {
    BRL,
    USD,
    EUR

    static Moeda ler(Object valor) {
        Moeda moeda = values().find { it.name() == valor }
        if (!moeda) {
            throw NegocioException.invalido("Escolha uma moeda: ${values().join(', ')}.")
        }
        return moeda
    }
}

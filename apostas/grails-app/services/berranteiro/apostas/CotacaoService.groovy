package berranteiro.apostas

import berranteiro.apostas.cotacao.ClienteCotacao
import berranteiro.apostas.erro.NegocioException
import groovy.util.logging.Slf4j

import java.math.RoundingMode
import java.time.Duration
import java.time.Instant

@Slf4j
class CotacaoService {

    static final Duration VALIDADE = Duration.ofSeconds(30)

    ClienteCotacao clienteCotacao

    private Map<Moeda, BigDecimal> cotacoes = [:]
    private Instant atualizadaEm
    private Instant consultadaEm = Instant.EPOCH

    synchronized Map<String, Object> consultar() {
        atualizar()
        return [
                base        : Moeda.BRL.name(),
                cotacoes    : ([(Moeda.BRL): 1.0] + cotacoes).collectEntries { [it.key.name(), it.value] },
                atualizadaEm: atualizadaEm?.toString(),
        ]
    }

    synchronized BigDecimal cotar(Moeda moeda) {
        if (moeda == Moeda.BRL) {
            return 1.0
        }
        atualizar()
        BigDecimal cotacao = cotacoes[moeda]
        if (!cotacao) {
            throw new NegocioException(503, 'COTACAO_INDISPONIVEL', 'A cotação está indisponível. Use BRL ou tente mais tarde.')
        }
        return cotacao
    }

    ValorMonetario paraReais(BigDecimal valor, Moeda moeda) {
        BigDecimal cotacao = cotar(moeda)
        BigDecimal emReais = (valor * cotacao).setScale(2, RoundingMode.HALF_UP)
        return new ValorMonetario(original: valor, moeda: moeda, cotacao: cotacao, emReais: emReais)
    }

    Map<String, Object> converter(BigDecimal valor, Moeda de, Moeda para) {
        BigDecimal resultado = (valor * cotar(de)).divide(cotar(para), 2, RoundingMode.HALF_UP)
        return [valor: valor, de: de.name(), para: para.name(), resultado: resultado]
    }

    private void atualizar() {
        if (Duration.between(consultadaEm, Instant.now()) < VALIDADE) {
            return
        }
        consultadaEm = Instant.now()
        try {
            cotacoes = clienteCotacao.buscar()
            atualizadaEm = consultadaEm
        } catch (IOException | RuntimeException e) {
            log.warn('Cotação indisponível; mantendo a última conhecida: {}', e.message)
        }
    }
}

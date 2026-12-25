package berranteiro.apostas

import berranteiro.apostas.odds.CalculadoraExoticas
import berranteiro.apostas.odds.CalculadoraPremios
import berranteiro.apostas.odds.Odd
import grails.gorm.transactions.Transactional

import java.text.NumberFormat
import java.time.Instant

class LiquidacaoService {

    private static final Locale BRASIL = new Locale('pt', 'BR')

    BancaService bancaService
    CarteiraService carteiraService

    @Transactional
    void fechar(Long corridaId, Instant largada) {
        Banca banca = bancaService.travar(corridaId)
        if (banca.estado != EstadoBanca.ABERTA) {
            return
        }
        pendentes(banca).findAll { it.criadaEm > largada }.each { estornar(it) }
        congelarOdds(banca)
        banca.largadaEm = largada
        banca.estado = EstadoBanca.FECHADA
        banca.save(failOnError: true)
    }

    @Transactional
    void pagar(Long corridaId, List<Integer> ordemChegada) {
        Banca banca = bancaService.travar(corridaId)
        if (banca.estado == EstadoBanca.PAGA) {
            return
        }
        if (banca.estado == EstadoBanca.ABERTA) {
            throw new IllegalStateException("A banca da corrida ${corridaId} ainda não foi fechada")
        }
        Map<Integer, Odd> odds = banca.odds
        pendentes(banca).each { liquidar(it, odds, ordemChegada) }
        banca.estado = EstadoBanca.PAGA
        banca.save(failOnError: true)
    }

    private void liquidar(Aposta aposta, Map<Integer, Odd> odds, List<Integer> ordemChegada) {
        if (!CalculadoraPremios.acertou(aposta.tipo, aposta.numeros, aposta.box, ordemChegada)) {
            aposta.estado = EstadoAposta.PERDIDA
            aposta.save(failOnError: true)
            return
        }
        BigDecimal retorno = CalculadoraPremios.retorno(aposta.tipo, combinacaoPremiada(aposta, ordemChegada), odds)
        aposta.premio = CalculadoraPremios.premio(aposta.valor, retorno)
        aposta.estado = EstadoAposta.GANHA
        aposta.save(failOnError: true)
        devolver(aposta, TipoLancamento.PREMIO, aposta.premio, 'Você ganhou')
    }

    private static List<Integer> combinacaoPremiada(Aposta aposta, List<Integer> ordemChegada) {
        return aposta.tipo.exotica ? CalculadoraExoticas.combinacaoVencedora(aposta.tipo, ordemChegada) : aposta.numeros
    }

    private void estornar(Aposta aposta) {
        if (!aposta.tipo.exotica) {
            aposta.banca.cavalos.find { it.numero == aposta.numeros.first() }.totalApostado -= aposta.valor
        }
        aposta.estado = EstadoAposta.ESTORNADA
        aposta.save(failOnError: true)
        devolver(aposta, TipoLancamento.ESTORNO, aposta.custo, 'A corrida já havia começado. Devolvemos')
    }

    private void devolver(Aposta aposta, TipoLancamento tipo, BigDecimal valor, String abertura) {
        String origem = "${aposta.rotulo} em ${aposta.banca.nome}"
        carteiraService.creditar(aposta.usuario.id, tipo, origem, ValorMonetario.emReais(valor))
        new Notificacao(
                usuario: aposta.usuario,
                corridaId: aposta.banca.corridaId,
                mensagem: "${abertura} ${NumberFormat.getCurrencyInstance(BRASIL).format(valor)}: ${origem}.",
                valor: valor,
        ).save(failOnError: true)
    }

    private static List<Aposta> pendentes(Banca banca) {
        return Aposta.findAllByBancaAndEstado(banca, EstadoAposta.PENDENTE).sort { a, b -> a.usuario.id <=> b.usuario.id ?: a.id <=> b.id }
    }

    private static void congelarOdds(Banca banca) {
        Map<Integer, Odd> odds = banca.odds
        banca.cavalos.each {
            Odd odd = odds[it.numero]
            it.numeradorFinal = odd.numerador
            it.denominadorFinal = odd.denominador
            it.premioFinal = odd.premio
        }
    }
}

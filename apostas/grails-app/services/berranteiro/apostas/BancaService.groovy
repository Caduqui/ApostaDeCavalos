package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException
import berranteiro.apostas.odds.Odd
import grails.gorm.transactions.ReadOnly
import grails.gorm.transactions.Transactional

import java.time.Instant

class BancaService {

    @ReadOnly
    Map<String, Object> consultar(Long corridaId) {
        Banca banca = Banca.findByCorridaId(corridaId)
        if (!banca) {
            throw NegocioException.naoEncontrado('A banca desta corrida ainda não abriu.')
        }
        return Apresentador.banca(banca)
    }

    @Transactional
    void abrir(Map<String, Object> evento) {
        Long corridaId = evento.corridaId as Long
        if (Banca.countByCorridaId(corridaId)) {
            return
        }
        Banca banca = new Banca(corridaId: corridaId, nome: evento.nome, tabela: TabelaOdds.findByPadrao(true))
        evento.participantes.each { Map<String, Object> participante ->
            banca.addToCavalos(new CavaloBanca(
                    numero: participante.numero as int,
                    nome: participante.cavalo,
                    chanceInicial: new BigDecimal(participante.chanceInicial.toString()),
            ))
        }
        banca.save(failOnError: true)
    }

    @Transactional
    void fechar(Long corridaId, Instant largada) {
        Banca banca = travar(corridaId)
        if (banca.estado != EstadoBanca.ABERTA) {
            return
        }
        congelarOdds(banca)
        banca.largadaEm = largada
        banca.estado = EstadoBanca.FECHADA
        banca.save(failOnError: true)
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

    Banca travar(Long numeroCorrida) {
        Long id = Banca.where { corridaId == numeroCorrida }.projections { property('id') }.get() as Long
        if (!id) {
            throw NegocioException.naoEncontrado('A banca desta corrida ainda não abriu.')
        }
        return Banca.lock(id)
    }
}

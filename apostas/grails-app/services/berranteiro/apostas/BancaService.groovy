package berranteiro.apostas

import berranteiro.apostas.erro.NegocioException
import grails.gorm.transactions.ReadOnly
import grails.gorm.transactions.Transactional

class BancaService {

    @ReadOnly
    Map<String, Object> consultar(Long corridaId) {
        return Apresentador.banca(buscar(corridaId))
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

    Banca buscar(Long corridaId) {
        return existente(Banca.findByCorridaId(corridaId))
    }

    Banca travar(Long numeroCorrida) {
        Long id = Banca.where { corridaId == numeroCorrida }.projections { property('id') }.get() as Long
        return existente(id ? Banca.lock(id) : null)
    }

    private static Banca existente(Banca banca) {
        if (!banca) {
            throw NegocioException.naoEncontrado('A banca desta corrida ainda não abriu.')
        }
        return banca
    }
}

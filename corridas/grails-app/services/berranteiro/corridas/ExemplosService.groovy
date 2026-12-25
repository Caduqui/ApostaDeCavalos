package berranteiro.corridas

import java.time.OffsetDateTime
import java.time.ZoneOffset

class ExemplosService {

    private static final List<Map<String, Object>> CORRIDAS = [
            [nome: 'Prêmio Berranteiro', local: 'Fazenda do Serjão', distancia: 1600, minutos: 15],
            [nome: 'Copa das Cavalgadas', local: 'Hipódromo da Lagoinha', distancia: 1200, minutos: 60],
            [nome: 'Clássico do Cerrado', local: 'Hipódromo da Lagoinha', distancia: 2000, minutos: 24 * 60],
            [nome: 'Grande Prêmio Colheita', local: 'Fazenda do Serjão', distancia: 2400, minutos: 72 * 60],
    ]

    CorridaService corridaService

    void criarCorridas() {
        if (Corrida.withNewSession { Corrida.count() }) {
            return
        }
        CORRIDAS.each { Map<String, Object> exemplo ->
            String largada = OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(exemplo.minutos as long).toString()
            corridaService.criar(new DadosCorrida(exemplo + [largadaPrevista: largada]))
        }
    }
}

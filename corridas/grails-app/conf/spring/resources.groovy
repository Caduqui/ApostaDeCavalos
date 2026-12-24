package spring

import berranteiro.corridas.importacao.ClienteWikidata
import berranteiro.corridas.importacao.GeradorEstatisticas
import berranteiro.corridas.mensageria.PublicadorEventos
import berranteiro.corridas.seguranca.ValidadorToken

beans = {
    clienteWikidata(ClienteWikidata, '${wikidata.url}')
    geradorEstatisticas(GeradorEstatisticas, new Random())
    validadorToken(ValidadorToken, '${jwt.segredo}')
    publicadorEventos(PublicadorEventos, ref('kafkaTemplate'))
}

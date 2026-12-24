package spring

import berranteiro.corridas.importacao.ClienteWikidata
import berranteiro.corridas.importacao.GeradorEstatisticas

beans = {
    clienteWikidata(ClienteWikidata, '${wikidata.url}')
    geradorEstatisticas(GeradorEstatisticas, new Random())
}

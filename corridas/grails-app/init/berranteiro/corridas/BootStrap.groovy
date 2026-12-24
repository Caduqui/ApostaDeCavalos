package berranteiro.corridas

import grails.util.Environment

class BootStrap {

    ImportacaoService importacaoService
    ExemplosService exemplosService

    def init = {
        if (Environment.current != Environment.TEST) {
            importacaoService.importarCavalos()
            importacaoService.importarJockeys()
            exemplosService.criarCorridas()
        }
    }
}

package berranteiro.corridas

import berranteiro.corridas.simulacao.MotorCorridas
import grails.util.Environment

class BootStrap {

    ImportacaoService importacaoService
    ExemplosService exemplosService
    MotorCorridas motorCorridas

    def init = {
        if (Environment.current != Environment.TEST) {
            importacaoService.importarCavalos()
            importacaoService.importarJockeys()
            exemplosService.criarCorridas()
            motorCorridas.iniciar()
        }
    }
}

package berranteiro.agendador

import grails.util.Environment

class BootStrap {

    Relogio relogio

    def init = {
        if (Environment.current != Environment.TEST) {
            relogio.iniciar()
        }
    }
}

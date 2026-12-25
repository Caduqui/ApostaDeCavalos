package berranteiro.agendador

import groovy.transform.CompileStatic
import groovy.util.logging.Slf4j

import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

@Slf4j
@CompileStatic
class Relogio {

    AgendamentoService agendamentoService

    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor()

    void iniciar() {
        executor.scheduleWithFixedDelay({ verificar() }, 1, 1, TimeUnit.SECONDS)
    }

    void parar() {
        executor.shutdownNow()
    }

    private void verificar() {
        try {
            agendamentoService.dispararVencidos()
        } catch (Exception e) {
            log.error('Falha ao disparar largadas; nova tentativa em 1 s', e)
        }
    }
}

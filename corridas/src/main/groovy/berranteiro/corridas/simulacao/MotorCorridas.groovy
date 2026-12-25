package berranteiro.corridas.simulacao

import berranteiro.corridas.SimulacaoService
import groovy.transform.CompileStatic
import groovy.util.logging.Slf4j

import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

@Slf4j
@CompileStatic
class MotorCorridas {

    static final long INTERVALO_MS = 500

    SimulacaoService simulacaoService

    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor()

    void iniciar() {
        executor.scheduleAtFixedRate({ avancar() }, INTERVALO_MS, INTERVALO_MS, TimeUnit.MILLISECONDS)
    }

    void parar() {
        executor.shutdownNow()
    }

    private void avancar() {
        try {
            simulacaoService.avancar()
        } catch (Exception e) {
            log.error('Falha ao avançar as corridas', e)
        }
    }
}

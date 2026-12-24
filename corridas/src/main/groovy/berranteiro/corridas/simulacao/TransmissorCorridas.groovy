package berranteiro.corridas.simulacao

import com.fasterxml.jackson.databind.ObjectMapper
import groovy.transform.CompileStatic

import javax.servlet.AsyncContext
import java.nio.charset.StandardCharsets
import java.util.concurrent.ConcurrentHashMap

@CompileStatic
class TransmissorCorridas {

    private final Map<Long, Set<AsyncContext>> conexoes = new ConcurrentHashMap<>()
    private final ObjectMapper json = new ObjectMapper()

    void conectar(Long corridaId, AsyncContext conexao, Map<String, Object> quadro) {
        if (enviar(conexao, quadro)) {
            conexoes.computeIfAbsent(corridaId) { Long id -> ConcurrentHashMap.<AsyncContext> newKeySet() }.add(conexao)
        }
    }

    void transmitir(Long corridaId, Map<String, Object> quadro) {
        conexoes[corridaId]?.each { AsyncContext conexao ->
            if (!enviar(conexao, quadro)) {
                conexoes[corridaId]?.remove(conexao)
            }
        }
    }

    void encerrar(Long corridaId) {
        conexoes.remove(corridaId)?.each { AsyncContext conexao -> concluir(conexao) }
    }

    private boolean enviar(AsyncContext conexao, Map<String, Object> quadro) {
        try {
            synchronized (conexao) {
                OutputStream saida = conexao.response.outputStream
                saida.write("data: ${json.writeValueAsString(quadro)}\n\n".getBytes(StandardCharsets.UTF_8))
                saida.flush()
            }
            return true
        } catch (IOException | IllegalStateException ignored) {
            concluir(conexao)
            return false
        }
    }

    private static void concluir(AsyncContext conexao) {
        try {
            conexao.complete()
        } catch (IllegalStateException ignored) {
            return
        }
    }
}

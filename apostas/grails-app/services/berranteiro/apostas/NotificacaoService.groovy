package berranteiro.apostas

import grails.gorm.transactions.ReadOnly
import grails.gorm.transactions.Transactional

class NotificacaoService {

    static final int LIMITE = 50

    @ReadOnly
    List<Map<String, Object>> listar(Long usuarioId) {
        List<Notificacao> notificacoes = Notificacao.findAllByUsuario(Usuario.load(usuarioId), [max: LIMITE, sort: 'id', order: 'desc'])
        return notificacoes.collect { Apresentador.notificacao(it) }
    }

    @Transactional
    void marcarLidas(Long usuarioId) {
        Notificacao.executeUpdate('update Notificacao set lida = true where lida = false and usuario.id = :id', [id: usuarioId])
    }
}

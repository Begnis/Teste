package com.example.bancodigital.servico;

import com.example.bancodigital.entidade.Conta;
import com.example.bancodigital.entidade.Transacao;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Serviço de Notificação.
 *
 * Em produção, aqui seria integrado um provedor real:
 * e-mail (SendGrid/SES), SMS (Twilio), push notification (FCM), etc.
 *
 * Nesta implementação, o envio é simulado via log estruturado,
 * que demonstra o ponto de extensão sem dependências externas.
 *
 * Por que separar em serviço próprio?
 *  - Single Responsibility: o serviço de transferência não precisa
 *    saber COMO notificar, apenas QUE deve notificar.
 *  - Em testes unitários, este serviço pode ser facilmente mockado
 *    com @MockBean sem efeitos colaterais reais.
 */
@Slf4j
@Service
public class NotificacaoServico {

    /**
     * Notifica o destinatário de uma transferência recebida.
     *
     * @param transacao  a transação concluída com sucesso
     */
    public void notificarTransferencia(Transacao transacao) {
        Conta destino = transacao.getContaDestino();
        BigDecimal valor = transacao.getValor();

        // Simula envio de notificação — substitua por chamada real aqui
        log.info(
            "[NOTIFICAÇÃO] Cliente '{}' (conta {}) recebeu uma transferência de R$ {} | Transação #{}",
            destino.getNome(),
            destino.getNumeroConta(),
            valor,
            transacao.getId()
        );

        if (transacao.getContaOrigem() != null) {
            log.info(
                "[NOTIFICAÇÃO] Cliente '{}' (conta {}) enviou R$ {} | Transação #{}",
                transacao.getContaOrigem().getNome(),
                transacao.getContaOrigem().getNumeroConta(),
                valor,
                transacao.getId()
            );
        }
    }
}

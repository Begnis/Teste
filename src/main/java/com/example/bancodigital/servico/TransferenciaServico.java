package com.example.bancodigital.servico;

import com.example.bancodigital.dto.Dtos.RequisicaoTransferencia;
import com.example.bancodigital.dto.Dtos.RespostaTransacao;
import com.example.bancodigital.entidade.Conta;
import com.example.bancodigital.entidade.Transacao;
import com.example.bancodigital.entidade.TipoTransacao;
import com.example.bancodigital.repositorio.ContaRepositorio;
import com.example.bancodigital.repositorio.TransacaoRepositorio;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Serviço de Transferência — coração do sistema.
 *
 * Decisões de design importantes:
 *
 * 1. @Transactional garante atomicidade: se qualquer passo falhar
 *    (débito, crédito ou gravação da transação), o banco faz rollback
 *    automaticamente — nenhum dinheiro some ou aparece do nada.
 *
 * 2. Saldo usa BigDecimal: essencial para evitar erros de ponto
 *    flutuante em valores monetários. Nunca use double para dinheiro.
 *
 * 3. Ordem de lock para evitar deadlock: sempre bloqueamos
 *    a conta de menor ID primeiro (locking ordering). Isso garante
 *    que duas transferências simultâneas A→B e B→A não travem uma
 *    à outra em deadlock.
 *
 * 4. O serviço chama NotificacaoServico após salvar a transação —
 *    separação de responsabilidades: transferência não sabe como notificar.
 */
@Service
@RequiredArgsConstructor
public class TransferenciaServico {

    private final ContaRepositorio     contaRepositorio;
    private final TransacaoRepositorio transacaoRepositorio;
    private final NotificacaoServico   notificacaoServico;
    private final ContaServico         contaServico;

    /**
     * Realiza uma transferência entre duas contas de forma atômica.
     *
     * Fluxo:
     *  1. Carrega as duas contas (com lock pessimista para concorrência)
     *  2. Valida saldo suficiente
     *  3. Debita a origem e credita o destino
     *  4. Persiste ambas as contas atualizadas
     *  5. Registra a Transacao no banco
     *  6. Dispara a notificação
     */
    @Transactional
    public RespostaTransacao transferir(RequisicaoTransferencia requisicao) {
        if (requisicao.getContaOrigemId().equals(requisicao.getContaDestinoId())) {
            throw new IllegalArgumentException("Conta de origem e destino não podem ser iguais.");
        }

        // Locking ordering: menor ID primeiro para evitar deadlock em alta concorrência
        Long idMenor = Math.min(requisicao.getContaOrigemId(), requisicao.getContaDestinoId());
        Long idMaior = Math.max(requisicao.getContaOrigemId(), requisicao.getContaDestinoId());

        Conta primeiraBloqueada  = contaRepositorio.findById(idMenor)
            .orElseThrow(() -> new EntityNotFoundException("Conta não encontrada: " + idMenor));
        Conta segundaBloqueada   = contaRepositorio.findById(idMaior)
            .orElseThrow(() -> new EntityNotFoundException("Conta não encontrada: " + idMaior));

        Conta origem  = primeiraBloqueada.getId().equals(requisicao.getContaOrigemId())
                        ? primeiraBloqueada : segundaBloqueada;
        Conta destino = primeiraBloqueada.getId().equals(requisicao.getContaDestinoId())
                        ? primeiraBloqueada : segundaBloqueada;

        BigDecimal valor = requisicao.getValor();

        if (origem.getSaldo().compareTo(valor) < 0) {
            throw new IllegalStateException(
                "Saldo insuficiente. Disponível: R$ " + origem.getSaldo() +
                " | Solicitado: R$ " + valor
            );
        }

        // Debita e credita
        origem.setSaldo(origem.getSaldo().subtract(valor));
        destino.setSaldo(destino.getSaldo().add(valor));

        contaRepositorio.save(origem);
        contaRepositorio.save(destino);

        // Registra a transação como trilha de auditoria
        Transacao transacao = new Transacao(
            origem, destino, valor,
            TipoTransacao.TRANSFERENCIA,
            requisicao.getDescricao()
        );
        transacaoRepositorio.save(transacao);

        // Notifica — feito após salvar para garantir que a transação existe no banco
        notificacaoServico.notificarTransferencia(transacao);

        return RespostaTransacao.deEntidade(transacao);
    }

    /* ── Consultas de histórico ─────────────────────────────────── */

    public List<RespostaTransacao> listarRecentes() {
        return transacaoRepositorio.findTop20ByOrderByDataHoraDesc()
            .stream().map(RespostaTransacao::deEntidade).toList();
    }

    public List<RespostaTransacao> buscarPorConta(Long contaId) {
        // Valida que a conta existe antes de buscar
        contaServico.buscarEntidadePorId(contaId);
        return transacaoRepositorio.buscarPorConta(contaId)
            .stream().map(RespostaTransacao::deEntidade).toList();
    }

    public List<RespostaTransacao> buscarPorPeriodo(LocalDate inicio, LocalDate fim) {
        LocalDateTime inicioDia = inicio.atStartOfDay();
        LocalDateTime fimDia    = fim.atTime(LocalTime.MAX);
        return transacaoRepositorio.buscarPorPeriodo(inicioDia, fimDia)
            .stream().map(RespostaTransacao::deEntidade).toList();
    }

    public List<RespostaTransacao> buscarPorContaEPeriodo(Long contaId,
                                                           LocalDate inicio,
                                                           LocalDate fim) {
        contaServico.buscarEntidadePorId(contaId);
        LocalDateTime inicioDia = inicio.atStartOfDay();
        LocalDateTime fimDia    = fim.atTime(LocalTime.MAX);
        return transacaoRepositorio.buscarPorContaEPeriodo(contaId, inicioDia, fimDia)
            .stream().map(RespostaTransacao::deEntidade).toList();
    }
}

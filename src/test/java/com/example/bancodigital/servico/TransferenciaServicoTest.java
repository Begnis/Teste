package com.example.bancodigital.servico;

import com.example.bancodigital.dto.Dtos.RequisicaoTransferencia;
import com.example.bancodigital.dto.Dtos.RespostaTransacao;
import com.example.bancodigital.entidade.Conta;
import com.example.bancodigital.entidade.TipoTransacao;
import com.example.bancodigital.entidade.Transacao;
import com.example.bancodigital.repositorio.ContaRepositorio;
import com.example.bancodigital.repositorio.TransacaoRepositorio;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Testes unitários do TransferenciaServico.
 *
 * Por que @ExtendWith(MockitoExtension.class)?
 *   Inicializa os mocks com @Mock e injeta no @InjectMocks
 *   sem precisar subir o contexto Spring — testes muito mais rápidos.
 *
 * Por que mockar os repositórios?
 *   O serviço não deve depender do banco real nos testes unitários.
 *   Testamos apenas a lógica de negócio isolada.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TransferenciaServico — Testes Unitários")
class TransferenciaServicoTest {

    @Mock ContaRepositorio     contaRepositorio;
    @Mock TransacaoRepositorio transacaoRepositorio;
    @Mock NotificacaoServico   notificacaoServico;
    @Mock ContaServico         contaServico;

    @InjectMocks
    TransferenciaServico transferenciaServico;

    private Conta contaAlice;
    private Conta contaBruno;

    @BeforeEach
    void setup() {
        contaAlice = new Conta("Alice", "0001-1", new BigDecimal("1000.00"));
        contaAlice = mockConta(contaAlice, 1L);

        contaBruno = new Conta("Bruno", "0002-2", new BigDecimal("500.00"));
        contaBruno = mockConta(contaBruno, 2L);
    }

    private Conta mockConta(Conta c, Long id) {
        // Usa reflexão via Lombok para setar ID (sem setter público)
        try {
            var campo = Conta.class.getDeclaredField("id");
            campo.setAccessible(true);
            campo.set(c, id);
        } catch (Exception ignored) {}
        return c;
    }

    /* ─── Cenários de sucesso ─────────────────────────────── */

    @Test
    @DisplayName("Deve transferir valor com sucesso e debitar/creditar corretamente")
    void deveTransferirComSucesso() {
        // Arrange
        when(contaRepositorio.findById(1L)).thenReturn(Optional.of(contaAlice));
        when(contaRepositorio.findById(2L)).thenReturn(Optional.of(contaBruno));

        Transacao transacaoSalva = new Transacao(
            contaAlice, contaBruno, new BigDecimal("200.00"),
            TipoTransacao.TRANSFERENCIA, "Teste"
        );
        when(transacaoRepositorio.save(any())).thenReturn(transacaoSalva);

        RequisicaoTransferencia req = new RequisicaoTransferencia(
            1L, 2L, new BigDecimal("200.00"), "Teste"
        );

        // Act
        RespostaTransacao resposta = transferenciaServico.transferir(req);

        // Assert
        assertThat(contaAlice.getSaldo()).isEqualByComparingTo("800.00");
        assertThat(contaBruno.getSaldo()).isEqualByComparingTo("700.00");
        verify(contaRepositorio, times(2)).save(any(Conta.class));
        verify(transacaoRepositorio).save(any(Transacao.class));
        verify(notificacaoServico).notificarTransferencia(any(Transacao.class));
    }

    /* ─── Cenários de falha ───────────────────────────────── */

    @Test
    @DisplayName("Deve lançar exceção quando saldo for insuficiente")
    void deveLancarExcecaoParaSaldoInsuficiente() {
        // Arrange: Alice tem apenas R$ 1000 e tenta enviar R$ 5000
        when(contaRepositorio.findById(1L)).thenReturn(Optional.of(contaAlice));
        when(contaRepositorio.findById(2L)).thenReturn(Optional.of(contaBruno));

        RequisicaoTransferencia req = new RequisicaoTransferencia(
            1L, 2L, new BigDecimal("5000.00"), null
        );

        // Act & Assert
        assertThatThrownBy(() -> transferenciaServico.transferir(req))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("Saldo insuficiente");

        // Nenhum save deve ter ocorrido
        verify(contaRepositorio, never()).save(any());
        verify(transacaoRepositorio, never()).save(any());
        verify(notificacaoServico, never()).notificarTransferencia(any());
    }

    @Test
    @DisplayName("Deve lançar exceção quando conta de origem e destino forem iguais")
    void deveLancarExcecaoParaContasIguais() {
        RequisicaoTransferencia req = new RequisicaoTransferencia(
            1L, 1L, new BigDecimal("100.00"), null
        );

        assertThatThrownBy(() -> transferenciaServico.transferir(req))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("iguais");
    }

    @Test
    @DisplayName("Deve lançar exceção quando a conta de origem não existir")
    void deveLancarExcecaoParaContaOrigemInexistente() {
        when(contaRepositorio.findById(1L)).thenReturn(Optional.empty());
        when(contaRepositorio.findById(2L)).thenReturn(Optional.of(contaBruno));

        RequisicaoTransferencia req = new RequisicaoTransferencia(
            1L, 2L, new BigDecimal("100.00"), null
        );

        assertThatThrownBy(() -> transferenciaServico.transferir(req))
            .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @DisplayName("Saldo da origem não deve ser alterado quando transferência falha")
    void saldoNaoDeveAlterarEmFalha() {
        BigDecimal saldoOriginal = contaAlice.getSaldo();
        when(contaRepositorio.findById(1L)).thenReturn(Optional.of(contaAlice));
        when(contaRepositorio.findById(2L)).thenReturn(Optional.of(contaBruno));

        RequisicaoTransferencia req = new RequisicaoTransferencia(
            1L, 2L, new BigDecimal("99999.00"), null
        );

        assertThatThrownBy(() -> transferenciaServico.transferir(req))
            .isInstanceOf(IllegalStateException.class);

        // Saldo deve permanecer intacto
        assertThat(contaAlice.getSaldo()).isEqualByComparingTo(saldoOriginal);
    }
}

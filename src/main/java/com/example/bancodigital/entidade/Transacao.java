package com.example.bancodigital.entidade;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Registro imutável de cada movimentação financeira ocorrida no sistema.
 *
 * Uma Transacao é gravada no banco ao final de cada operação bem-sucedida
 * e nunca é editada — serve como trilha de auditoria (audit trail).
 *
 * Campos:
 *  - contaOrigem:  quem enviou (null para depósitos externos)
 *  - contaDestino: quem recebeu
 *  - valor:        montante transferido
 *  - tipo:         TRANSFERENCIA | DEPOSITO | SAQUE
 *  - dataHora:     timestamp do momento exato da operação
 *  - descricao:    mensagem opcional enviada pelo cliente
 */
@Entity
@Data
@NoArgsConstructor
public class Transacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Conta que enviou os fundos.
     * Pode ser null em depósitos (dinheiro externo entrando no sistema).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conta_origem_id")
    private Conta contaOrigem;

    /**
     * Conta que recebeu os fundos. Sempre obrigatória.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conta_destino_id", nullable = false)
    private Conta contaDestino;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoTransacao tipo;

    /**
     * Timestamp gerado automaticamente no momento da criação.
     * Nunca é alterado após a inserção.
     */
    @Column(name = "data_hora", nullable = false, updatable = false)
    private LocalDateTime dataHora;

    private String descricao;

    @PrePersist
    private void preenchDataHora() {
        this.dataHora = LocalDateTime.now();
    }

    public Transacao(Conta contaOrigem, Conta contaDestino,
                     BigDecimal valor, TipoTransacao tipo, String descricao) {
        this.contaOrigem  = contaOrigem;
        this.contaDestino = contaDestino;
        this.valor        = valor;
        this.tipo         = tipo;
        this.descricao    = descricao;
    }
}

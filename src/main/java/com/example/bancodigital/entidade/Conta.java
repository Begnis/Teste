package com.example.bancodigital.entidade;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Representa uma conta bancária de um cliente no sistema.
 * Contém saldo, dados do titular e número de conta.
 */
@Entity
@Data
@NoArgsConstructor
public class Conta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(name = "numero_conta", nullable = false, unique = true)
    private String numeroConta;

    /**
     * Saldo atual da conta.
     * Usa BigDecimal para garantir precisão em operações financeiras.
     * NUNCA use double ou float para valores monetários.
     */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal saldo;

    public Conta(String nome, String numeroConta, BigDecimal saldo) {
        this.nome        = nome;
        this.numeroConta = numeroConta;
        this.saldo       = saldo;
    }
}

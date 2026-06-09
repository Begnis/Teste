package com.example.bancodigital.dto;

import com.example.bancodigital.entidade.Conta;
import com.example.bancodigital.entidade.Transacao;
import com.example.bancodigital.entidade.TipoTransacao;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Conjunto de DTOs (Data Transfer Objects) do sistema.
 *
 * Por que usar DTOs?
 *  1. As entidades JPA não devem ser expostas diretamente na API —
 *     isso causaria problemas de serialização circular e acoplaria
 *     o contrato da API ao modelo do banco.
 *  2. DTOs permitem validar a entrada (@NotNull, @DecimalMin) antes
 *     de chegar ao serviço.
 *  3. Permitem formatar a saída exatamente como o cliente precisa,
 *     sem expor campos sensíveis.
 */
public class Dtos {

    /* ── Entrada ──────────────────────────────────────────────── */

    /** Payload recebido pelo endpoint POST /api/transferencias */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RequisicaoTransferencia {

        @NotNull(message = "ID da conta de origem é obrigatório")
        private Long contaOrigemId;

        @NotNull(message = "ID da conta de destino é obrigatório")
        private Long contaDestinoId;

        @NotNull(message = "Valor é obrigatório")
        @DecimalMin(value = "0.01", message = "Valor mínimo de transferência: R$ 0,01")
        private BigDecimal valor;

        private String descricao;
    }

    /** Payload para criação de conta via POST /api/contas */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RequisicaoConta {

        @NotNull(message = "Nome é obrigatório")
        private String nome;

        @NotNull(message = "Número da conta é obrigatório")
        private String numeroConta;

        @NotNull(message = "Saldo inicial é obrigatório")
        @DecimalMin(value = "0.00", message = "Saldo inicial não pode ser negativo")
        private BigDecimal saldoInicial;
    }

    /* ── Saída ────────────────────────────────────────────────── */

    /** Resposta ao listar ou consultar uma conta */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RespostaConta {
        private Long       id;
        private String     nome;
        private String     numeroConta;
        private BigDecimal saldo;

        public static RespostaConta deEntidade(Conta c) {
            return new RespostaConta(c.getId(), c.getNome(), c.getNumeroConta(), c.getSaldo());
        }
    }

    /** Resposta para cada transação — usada tanto na API quanto na view */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RespostaTransacao {
        private Long          id;
        private String        contaOrigemNome;
        private String        contaOrigemNumero;
        private String        contaDestinoNome;
        private String        contaDestinoNumero;
        private BigDecimal    valor;
        private TipoTransacao tipo;
        private LocalDateTime dataHora;
        private String        descricao;

        public static RespostaTransacao deEntidade(Transacao t) {
            RespostaTransacao dto = new RespostaTransacao();
            dto.setId(t.getId());
            dto.setValor(t.getValor());
            dto.setTipo(t.getTipo());
            dto.setDataHora(t.getDataHora());
            dto.setDescricao(t.getDescricao());

            if (t.getContaOrigem() != null) {
                dto.setContaOrigemNome(t.getContaOrigem().getNome());
                dto.setContaOrigemNumero(t.getContaOrigem().getNumeroConta());
            } else {
                dto.setContaOrigemNome("Externo");
                dto.setContaOrigemNumero("—");
            }

            dto.setContaDestinoNome(t.getContaDestino().getNome());
            dto.setContaDestinoNumero(t.getContaDestino().getNumeroConta());
            return dto;
        }
    }
}

package com.example.bancodigital.controlador;

import com.example.bancodigital.dto.Dtos.RequisicaoTransferencia;
import com.example.bancodigital.dto.Dtos.RespostaTransacao;
import com.example.bancodigital.servico.TransferenciaServico;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transferencias")
@RequiredArgsConstructor
@Tag(name = "Transferências", description = "Transferências entre contas e consulta de histórico")
public class TransferenciaControlador {

    private final TransferenciaServico transferenciaServico;

    /* ── Transferência ──────────────────────────────────────────── */

    @PostMapping
    @Operation(summary = "Realiza uma transferência entre duas contas")
    public ResponseEntity<RespostaTransacao> transferir(
            @Valid @RequestBody RequisicaoTransferencia requisicao) {
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(transferenciaServico.transferir(requisicao));
    }

    /* ── Histórico / Extrato ────────────────────────────────────── */

    @GetMapping
    @Operation(summary = "Lista as 20 transações mais recentes do sistema")
    public ResponseEntity<List<RespostaTransacao>> listarRecentes() {
        return ResponseEntity.ok(transferenciaServico.listarRecentes());
    }

    @GetMapping("/conta/{contaId}")
    @Operation(summary = "Busca todas as transações de uma conta (como origem ou destino)")
    public ResponseEntity<List<RespostaTransacao>> buscarPorConta(
            @Parameter(description = "ID da conta") @PathVariable Long contaId) {
        return ResponseEntity.ok(transferenciaServico.buscarPorConta(contaId));
    }

    @GetMapping("/periodo")
    @Operation(summary = "Busca transações em um período de datas (formato: yyyy-MM-dd)")
    public ResponseEntity<List<RespostaTransacao>> buscarPorPeriodo(
            @Parameter(description = "Data inicial (yyyy-MM-dd)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @Parameter(description = "Data final (yyyy-MM-dd)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return ResponseEntity.ok(transferenciaServico.buscarPorPeriodo(inicio, fim));
    }

    @GetMapping("/conta/{contaId}/periodo")
    @Operation(summary = "Busca transações de uma conta em um período específico")
    public ResponseEntity<List<RespostaTransacao>> buscarPorContaEPeriodo(
            @PathVariable Long contaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return ResponseEntity.ok(
            transferenciaServico.buscarPorContaEPeriodo(contaId, inicio, fim));
    }
}

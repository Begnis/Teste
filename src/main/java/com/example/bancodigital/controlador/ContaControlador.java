package com.example.bancodigital.controlador;

import com.example.bancodigital.dto.Dtos.RequisicaoConta;
import com.example.bancodigital.dto.Dtos.RespostaConta;
import com.example.bancodigital.servico.ContaServico;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contas")
@RequiredArgsConstructor
@Tag(name = "Contas", description = "Gestão de contas bancárias")
public class ContaControlador {

    private final ContaServico contaServico;

    @GetMapping
    @Operation(summary = "Lista todas as contas cadastradas")
    public ResponseEntity<List<RespostaConta>> listarTodas() {
        return ResponseEntity.ok(contaServico.listarTodas());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma conta pelo ID")
    public ResponseEntity<RespostaConta> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(contaServico.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova conta com saldo inicial")
    public ResponseEntity<RespostaConta> criar(@Valid @RequestBody RequisicaoConta requisicao) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contaServico.criar(requisicao));
    }
}

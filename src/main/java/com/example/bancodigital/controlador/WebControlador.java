package com.example.bancodigital.controlador;

import com.example.bancodigital.dto.Dtos.RequisicaoTransferencia;
import com.example.bancodigital.servico.ContaServico;
import com.example.bancodigital.servico.TransferenciaServico;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
public class WebControlador {

    private final ContaServico       contaServico;
    private final TransferenciaServico transferenciaServico;

    /* ── Dashboard principal ────────────────────────────────────── */

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("contas",     contaServico.listarTodas());
        model.addAttribute("recentes",   transferenciaServico.listarRecentes());
        model.addAttribute("requisicao", new RequisicaoTransferencia());
        return "index";
    }

    /* ── Transferência via formulário ───────────────────────────── */

    @PostMapping("/transferir")
    public String transferir(@ModelAttribute RequisicaoTransferencia requisicao,
                             RedirectAttributes ra) {
        try {
            transferenciaServico.transferir(requisicao);
            ra.addFlashAttribute("sucessoMsg", "Transferência realizada com sucesso!");
        } catch (Exception ex) {
            ra.addFlashAttribute("erroMsg", ex.getMessage());
        }
        return "redirect:/";
    }

    /* ── Extrato / Consulta de transações ───────────────────────── */

    @GetMapping("/extrato")
    public String extrato(
            @RequestParam(required = false) Long contaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            Model model) {

        model.addAttribute("contas",    contaServico.listarTodas());
        model.addAttribute("contaId",   contaId);
        model.addAttribute("inicio",    inicio);
        model.addAttribute("fim",       fim);

        // Aplica filtros conforme parâmetros presentes
        if (contaId != null && inicio != null && fim != null) {
            model.addAttribute("transacoes",
                transferenciaServico.buscarPorContaEPeriodo(contaId, inicio, fim));
        } else if (contaId != null) {
            model.addAttribute("transacoes",
                transferenciaServico.buscarPorConta(contaId));
        } else if (inicio != null && fim != null) {
            model.addAttribute("transacoes",
                transferenciaServico.buscarPorPeriodo(inicio, fim));
        } else {
            model.addAttribute("transacoes",
                transferenciaServico.listarRecentes());
        }

        return "extrato";
    }
}

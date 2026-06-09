package com.example.bancodigital.servico;

import com.example.bancodigital.dto.Dtos.RequisicaoConta;
import com.example.bancodigital.dto.Dtos.RespostaConta;
import com.example.bancodigital.entidade.Conta;
import com.example.bancodigital.repositorio.ContaRepositorio;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Serviço de Conta — operações de negócio relacionadas a contas bancárias.
 */
@Service
@RequiredArgsConstructor
public class ContaServico {

    private final ContaRepositorio contaRepositorio;

    public List<RespostaConta> listarTodas() {
        return contaRepositorio.findAll()
            .stream()
            .map(RespostaConta::deEntidade)
            .toList();
    }

    public RespostaConta buscarPorId(Long id) {
        return RespostaConta.deEntidade(buscarEntidadePorId(id));
    }

    /** Método interno que retorna a entidade — usado pelos outros serviços. */
    public Conta buscarEntidadePorId(Long id) {
        return contaRepositorio.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Conta não encontrada: " + id));
    }

    @Transactional
    public RespostaConta criar(RequisicaoConta requisicao) {
        Conta nova = new Conta(
            requisicao.getNome(),
            requisicao.getNumeroConta(),
            requisicao.getSaldoInicial()
        );
        return RespostaConta.deEntidade(contaRepositorio.save(nova));
    }
}

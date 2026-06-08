package com.example.bancodigital.repositorio;

import com.example.bancodigital.entidade.Conta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositório de Conta — operações de persistência delegadas ao Spring Data JPA.
 */
@Repository
public interface ContaRepositorio extends JpaRepository<Conta, Long> {

    Optional<Conta> findByNumeroConta(String numeroConta);

    List<Conta> findByNomeContainingIgnoreCase(String nome);
}

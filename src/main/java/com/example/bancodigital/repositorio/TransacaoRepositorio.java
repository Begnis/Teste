package com.example.bancodigital.repositorio;

import com.example.bancodigital.entidade.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositório de Transacao.
 *
 * Oferece consultas customizadas para o histórico financeiro:
 *  - por conta (origem ou destino)
 *  - por período de datas
 *  - combinando conta + período
 */
@Repository
public interface TransacaoRepositorio extends JpaRepository<Transacao, Long> {

    /**
     * Todas as transações em que a conta participou (como origem OU destino).
     * Resultado ordenado do mais recente para o mais antigo.
     */
    @Query("""
        SELECT t FROM Transacao t
        WHERE t.contaOrigem.id = :contaId
           OR t.contaDestino.id = :contaId
        ORDER BY t.dataHora DESC
        """)
    List<Transacao> buscarPorConta(@Param("contaId") Long contaId);

    /**
     * Transações dentro de um intervalo de datas.
     */
    @Query("""
        SELECT t FROM Transacao t
        WHERE t.dataHora BETWEEN :inicio AND :fim
        ORDER BY t.dataHora DESC
        """)
    List<Transacao> buscarPorPeriodo(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim")    LocalDateTime fim);

    /**
     * Transações de uma conta específica dentro de um período.
     * Combinação dos dois filtros acima — útil para extratos filtrados.
     */
    @Query("""
        SELECT t FROM Transacao t
        WHERE (t.contaOrigem.id = :contaId OR t.contaDestino.id = :contaId)
          AND t.dataHora BETWEEN :inicio AND :fim
        ORDER BY t.dataHora DESC
        """)
    List<Transacao> buscarPorContaEPeriodo(
            @Param("contaId") Long contaId,
            @Param("inicio")  LocalDateTime inicio,
            @Param("fim")     LocalDateTime fim);

    /** Últimas N transações do sistema — útil para dashboard. */
    List<Transacao> findTop20ByOrderByDataHoraDesc();
}

package com.barbearia.repository;

import com.barbearia.entity.Agendamento;
import com.barbearia.enums.StatusAgendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    List<Agendamento> findByBarbeiroId(Long barbeiroId);

    List<Agendamento> findByClienteId(Long clienteId);

    @Query("""
    SELECT COUNT(a) > 0 FROM Agendamento a
    WHERE a.barbeiro.id = :barbeiroId
      AND a.status NOT IN ('CANCELADO')
      AND :novoInicio < a.dataHora + :duracaoMinutos minute
      AND a.dataHora < :novoInicio + :duracaoMinutos minute
      AND (:agendamentoId IS NULL OR a.id <> :agendamentoId)
""")
    boolean existeConflito(
            @Param("barbeiroId") Long barbeiroId,
            @Param("novoInicio") LocalDateTime novoInicio,
            @Param("duracaoMinutos") Integer duracaoMinutos,
            @Param("agendamentoId") Long agendamentoId
    );

    List<Agendamento> findByStatus(StatusAgendamento status);
}

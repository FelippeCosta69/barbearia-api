package com.barbearia.repository;

import com.barbearia.entity.HorarioTrabalho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

@Repository
public interface HorarioTrabalhoRepository extends JpaRepository<HorarioTrabalho, Long> {
    List<HorarioTrabalho> findByBarbeiroId(Long barbeiroId);
    Optional<HorarioTrabalho> findByBarbeiroIdAndDiaSemana(Long barbeiroId, DayOfWeek diaSemana);
}

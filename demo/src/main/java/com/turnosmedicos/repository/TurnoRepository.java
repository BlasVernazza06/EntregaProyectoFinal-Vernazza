package com.turnosmedicos.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.turnosmedicos.models.Medico;
import com.turnosmedicos.models.Turno;

@Repository
public interface TurnoRepository extends JpaRepository<Turno, Long> {
    boolean existsByMedicoAndFechaHora(Medico medico, LocalDateTime fechaHora);
    List<Turno> findByPacienteId(Long pacienteId);
    List<Turno> findByMedicoId(Long medicoId);
}

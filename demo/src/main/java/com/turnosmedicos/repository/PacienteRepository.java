package com.turnosmedicos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.turnosmedicos.models.Paciente;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {
}


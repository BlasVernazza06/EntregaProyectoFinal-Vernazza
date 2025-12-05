package com.turnosmedicos.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.turnosmedicos.dto.TurnoDTO;
import com.turnosmedicos.models.Medico;
import com.turnosmedicos.models.Paciente;
import com.turnosmedicos.models.Turno;
import com.turnosmedicos.repository.MedicoRepository;
import com.turnosmedicos.repository.PacienteRepository;
import com.turnosmedicos.repository.TurnoRepository;

@Service
public class TurnoService {

    @Autowired
    private TurnoRepository turnoRepository;

    @Autowired
    private MedicoRepository medicoRepository;

    @Autowired
    private PacienteRepository pacienteRepository;

    public List<Turno> findAll() {
        return turnoRepository.findAll();
    }

    public Turno findById(Long id) {
        return turnoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Turno no encontrado con ID: " + id));
    }

    public Turno createFromDTO(TurnoDTO turnoDTO) {
        // Buscar el médico por ID
        Medico medico = medicoRepository.findById(turnoDTO.getMedicoId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Médico no encontrado con ID: " + turnoDTO.getMedicoId()));

        // Buscar el paciente por ID
        Paciente paciente = pacienteRepository.findById(turnoDTO.getPacienteId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Paciente no encontrado con ID: " + turnoDTO.getPacienteId()));

        // Crear el turno con las entidades completas
        Turno turno = new Turno();
        turno.setMedico(medico);
        turno.setPaciente(paciente);
        turno.setFechaHora(turnoDTO.getFechaHora());
        turno.setMotivo(turnoDTO.getMotivo());
        turno.setEstado(turnoDTO.getEstado() != null ? turnoDTO.getEstado() : "PENDIENTE");

        return turnoRepository.save(turno);
    }

    public Turno updateFromDTO(Long id, TurnoDTO turnoDTO) {
        Turno turnoExistente = findById(id);

        // Verificar y actualizar médico si cambió
        if (turnoDTO.getMedicoId() != null) {
            Medico medico = medicoRepository.findById(turnoDTO.getMedicoId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Médico no encontrado con ID: " + turnoDTO.getMedicoId()));
            turnoExistente.setMedico(medico);
        }

        // Verificar y actualizar paciente si cambió
        if (turnoDTO.getPacienteId() != null) {
            Paciente paciente = pacienteRepository.findById(turnoDTO.getPacienteId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Paciente no encontrado con ID: " + turnoDTO.getPacienteId()));
            turnoExistente.setPaciente(paciente);
        }

        if (turnoDTO.getFechaHora() != null) {
            turnoExistente.setFechaHora(turnoDTO.getFechaHora());
        }
        if (turnoDTO.getMotivo() != null) {
            turnoExistente.setMotivo(turnoDTO.getMotivo());
        }
        if (turnoDTO.getEstado() != null) {
            turnoExistente.setEstado(turnoDTO.getEstado());
        }

        return turnoRepository.save(turnoExistente);
    }

    public void deleteById(Long id) {
        if (!turnoRepository.existsById(id)) {
            throw new IllegalArgumentException("Turno no encontrado con ID: " + id);
        }
        turnoRepository.deleteById(id);
    }

    @org.springframework.transaction.annotation.Transactional
    public Turno cancelarTurno(Long turnoId) {
        Turno turno = findById(turnoId);
        
        // Verificar que el turno no esté ya cancelado
        if ("CANCELADO".equals(turno.getEstado())) {
            throw new IllegalStateException("El turno ya está cancelado");
        }
        
        // Cambiar estado a CANCELADO
        turno.setEstado("CANCELADO");
        
        return turnoRepository.save(turno);
    }

    @org.springframework.transaction.annotation.Transactional
    public Turno reasignarTurno(Long turnoIdViejo, Long turnoIdNuevo) {
        // Obtener el turno viejo
        Turno turnoViejo = findById(turnoIdViejo);
        
        // Verificar que el turno viejo no esté cancelado
        if ("CANCELADO".equals(turnoViejo.getEstado())) {
            throw new IllegalStateException("No se puede reasignar un turno cancelado");
        }
        
        // Obtener el turno nuevo
        Turno turnoNuevo = findById(turnoIdNuevo);
        
        // Verificar que el turno nuevo esté disponible (cancelado o disponible)
        // Un turno disponible es uno que está cancelado o en estado DISPONIBLE
        String estadoNuevo = turnoNuevo.getEstado();
        if (estadoNuevo != null && !"CANCELADO".equals(estadoNuevo) && !"DISPONIBLE".equals(estadoNuevo)) {
            throw new IllegalStateException("El turno nuevo no está disponible. Debe estar cancelado o disponible.");
        }
        
        // Verificar que el turno nuevo no tenga un paciente activo (a menos que esté cancelado)
        if (!"CANCELADO".equals(estadoNuevo) && turnoNuevo.getPaciente() != null 
            && !turnoNuevo.getPaciente().getId().equals(turnoViejo.getPaciente().getId())) {
            throw new IllegalStateException("El turno nuevo ya tiene un paciente asignado");
        }
        
        // Guardar el paciente del turno viejo
        Paciente paciente = turnoViejo.getPaciente();
        
        // Liberar el turno viejo (cambiar estado a CANCELADO)
        turnoViejo.setEstado("CANCELADO");
        turnoRepository.save(turnoViejo);
        
        // Asignar el paciente al turno nuevo
        turnoNuevo.setPaciente(paciente);
        turnoNuevo.setEstado("PENDIENTE");
        if (turnoViejo.getMotivo() != null) {
            turnoNuevo.setMotivo(turnoViejo.getMotivo());
        }
        
        return turnoRepository.save(turnoNuevo);
    }
}
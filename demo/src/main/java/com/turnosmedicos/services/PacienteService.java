package com.turnosmedicos.services;

// imports necesarios
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import org.springframework.transaction.annotation.Transactional;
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
public class PacienteService {

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private MedicoRepository medicoRepository;

    @Autowired
    private TurnoRepository turnoRepository;

    @Autowired
    private WorldClockService worldClockService;

    public List<Paciente> findAll() {
        return pacienteRepository.findAll();
    }

    public Paciente findById(Long id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado con ID: " + id));
    }

    public Paciente save(Paciente paciente) {
        return pacienteRepository.save(paciente);
    }

    public Paciente update(Long id, Paciente pacienteActualizado) {
        Paciente paciente = findById(id);
        paciente.setNombre(pacienteActualizado.getNombre());
        paciente.setApellido(pacienteActualizado.getApellido());
        paciente.setDni(pacienteActualizado.getDni());
        paciente.setTelefono(pacienteActualizado.getTelefono());
        paciente.setEmail(pacienteActualizado.getEmail());
        return pacienteRepository.save(paciente);
    }

    public void deleteById(Long id) {
        if (!pacienteRepository.existsById(id)) {
            throw new IllegalArgumentException("Paciente no encontrado con ID: " + id);
        }
        pacienteRepository.deleteById(id);
    }

    // MÉTODO QUE PROBABLEMENTE FALTA
    @Transactional
    public Turno reservarTurno(Long pacienteId, Long medicoId, String fechaStr, String motivo) {

        Paciente paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));

        Medico medico = medicoRepository.findById(medicoId)
                .orElseThrow(() -> new IllegalArgumentException("Medico no encontrado"));

        // Parseo fecha (ISO) - intenta múltiples formatos
        LocalDateTime fechaHora;
        try {
            // Formatos comunes que se intentarán en orden
            DateTimeFormatter[] formatos = {
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"),      // 2025-12-10T14:30
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"),  // 2025-12-10T14:30:00
                DateTimeFormatter.ISO_LOCAL_DATE_TIME,                  // Formato ISO estándar
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),        // 2025-12-10 14:30 (con espacio)
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")     // 2025-12-10 14:30:00 (con espacio)
            };
            
            fechaHora = null;
            
            for (DateTimeFormatter formato : formatos) {
                try {
                    fechaHora = LocalDateTime.parse(fechaStr, formato);
                    break; // Si funciona, salir del bucle
                } catch (DateTimeParseException e) {
                    continue; // Intentar siguiente formato
                }
            }
            
            if (fechaHora == null) {
                throw new IllegalArgumentException(
                    "Formato de fecha inválido: '" + fechaStr + "'. " +
                    "Formatos aceptados: yyyy-MM-ddTHH:mm (ej: 2025-12-10T14:30) o yyyy-MM-dd HH:mm (ej: 2025-12-10 14:30)"
                );
            }
        } catch (IllegalArgumentException e) {
            throw e; // Re-lanzar nuestro error personalizado
        } catch (Exception e) {
            throw new IllegalArgumentException(
                "Error al parsear la fecha: '" + fechaStr + "'. " +
                "Formato esperado: yyyy-MM-ddTHH:mm (ejemplo: 2025-12-10T14:30)"
            );
        }

        // Validar disponibilidad: no exista un turno para el mismo medico en la misma fecha/hora
        boolean ocupado = turnoRepository.existsByMedicoAndFechaHora(medico, fechaHora);
        if (ocupado) {
            throw new IllegalStateException("El médico ya tiene un turno en esa fecha/hora");
        }

        // Crear turno
        Turno nuevo = new Turno();
        nuevo.setMedico(medico);
        nuevo.setPaciente(paciente);
        nuevo.setFechaHora(fechaHora);
        nuevo.setMotivo(motivo != null ? motivo : "");
        nuevo.setEstado("PENDIENTE");

        return turnoRepository.save(nuevo);
    }

    // método para obtener turnos por paciente (opcional)
    public List<Turno> obtenerTurnosDePaciente(Long pacienteId) {
        return turnoRepository.findByPacienteId(pacienteId);
    }

    // método para obtener historial de turnos del paciente (futuros y pasados)
    public com.turnosmedicos.dto.HistorialTurnosDTO obtenerHistorialTurnos(Long pacienteId) {
        // Verificar que el paciente existe
        if (!pacienteRepository.existsById(pacienteId)) {
            throw new IllegalArgumentException("Paciente no encontrado con ID: " + pacienteId);
        }

        // Obtener todos los turnos del paciente
        List<Turno> todosLosTurnos = turnoRepository.findByPacienteId(pacienteId);

        // Separar en futuros y pasados
        LocalDateTime ahora = LocalDateTime.now();
        
        List<TurnoDTO> turnosFuturos = todosLosTurnos.stream()
                .filter(turno -> turno.getFechaHora().isAfter(ahora))
                .map(TurnoDTO::fromEntity)
                .collect(java.util.stream.Collectors.toList());

        List<TurnoDTO> turnosPasados = todosLosTurnos.stream()
                .filter(turno -> turno.getFechaHora().isBefore(ahora) || turno.getFechaHora().isEqual(ahora))
                .map(TurnoDTO::fromEntity)
                .collect(java.util.stream.Collectors.toList());

        return new com.turnosmedicos.dto.HistorialTurnosDTO(turnosFuturos, turnosPasados);
    }
}
package com.turnosmedicos.controllers;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.turnosmedicos.dto.HistorialTurnosDTO;
import com.turnosmedicos.dto.PacienteDTO;
import com.turnosmedicos.dto.ReservarTurnoRequest;
import com.turnosmedicos.dto.TurnoDTO;
import com.turnosmedicos.models.Paciente;
import com.turnosmedicos.models.Turno;
import com.turnosmedicos.responses.ErrorResponse;
import com.turnosmedicos.services.PacienteService;

@RestController
@RequestMapping("/api/pacientes")
public class PacienteController {

    @Autowired
    private PacienteService pacienteService;

    @GetMapping
    public ResponseEntity<List<PacienteDTO>> getAllPacientes() {
        try {
            List<PacienteDTO> pacientes = pacienteService.findAll()
                    .stream()
                    .map(PacienteDTO::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(pacientes);
        } catch (Exception err) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{pacienteId}/turnos-reservados")
    public ResponseEntity<?> getHistorialTurnos(@PathVariable Long pacienteId) {
        try {
            HistorialTurnosDTO historial = pacienteService.obtenerHistorialTurnos(pacienteId);
            return ResponseEntity.ok(historial);
        } catch (IllegalArgumentException err) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Paciente no encontrado", err.getMessage()));
        } catch (Exception err) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error interno del servidor", err.getMessage()));
        }
    }

    @GetMapping("/{pacienteId}")
    public ResponseEntity<PacienteDTO> getPacienteById(@PathVariable Long pacienteId) {
        try {
            Paciente paciente = pacienteService.findById(pacienteId);
            return ResponseEntity.ok(PacienteDTO.fromEntity(paciente));
        } catch (IllegalArgumentException err) {
            return ResponseEntity.notFound().build();
        } catch (Exception err) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @PostMapping("/create")
    public ResponseEntity<PacienteDTO> createPaciente(@RequestBody PacienteDTO pacienteDTO) {
        try {
            Paciente pacienteCreado = pacienteService.save(pacienteDTO.toEntity());
            return ResponseEntity.status(HttpStatus.CREATED).body(PacienteDTO.fromEntity(pacienteCreado));
        } catch (IllegalStateException err) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception err) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/{pacienteId}")
    public ResponseEntity<PacienteDTO> updatePacienteById(@PathVariable Long pacienteId,
            @RequestBody PacienteDTO pacienteDTO) {
        try {
            Paciente pacienteActualizado = pacienteDTO.toEntity();
            pacienteActualizado.setId(pacienteId);
            Paciente paciente = pacienteService.update(pacienteId, pacienteActualizado);
            return ResponseEntity.ok(PacienteDTO.fromEntity(paciente));
        } catch (IllegalArgumentException err) {
            return ResponseEntity.notFound().build();
        } catch (Exception err) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @DeleteMapping("/{pacienteId}")
    public ResponseEntity<Void> deleteById(@PathVariable Long pacienteId) {
        try {
            pacienteService.deleteById(pacienteId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException err) {
            return ResponseEntity.notFound().build();
        } catch (Exception err) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/reservar")
    public ResponseEntity<?> createReserva(@RequestBody ReservarTurnoRequest req) {
        try {
            Turno turno = pacienteService.reservarTurno(
                    req.getPacienteId(),
                    req.getMedicoId(),
                    req.getFecha(),
                    req.getMotivo()
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(TurnoDTO.fromEntity(turno));

        } catch (IllegalArgumentException err) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Error en la solicitud", err.getMessage()));
        } catch (IllegalStateException err) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErrorResponse("Conflicto", err.getMessage()));
        } catch (Exception err) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error interno del servidor", err.getMessage()));
        }
    }

}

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.turnosmedicos.dto.TurnoDTO;
import com.turnosmedicos.models.Turno;
import com.turnosmedicos.services.TurnoService;

@RestController
@RequestMapping("/api/turnos")
public class TurnoController {

    @Autowired
    private TurnoService turnoService;

    @GetMapping
    public ResponseEntity<List<TurnoDTO>> getAllTurnos() {
        try {
            List<TurnoDTO> turnos = turnoService.findAll()
                    .stream()
                    .map(TurnoDTO::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(turnos);
        } catch (Exception err) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{turnoId}")
    public ResponseEntity<TurnoDTO> getTurnoById(@PathVariable Long turnoId) {
        try {
            Turno turno = turnoService.findById(turnoId);
            return ResponseEntity.ok(TurnoDTO.fromEntity(turno));
        } catch (IllegalArgumentException err) {
            return ResponseEntity.notFound().build();
        } catch (Exception err) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/create")
    public ResponseEntity<TurnoDTO> createTurno(@RequestBody TurnoDTO turnoDTO) {
        try {
            Turno turnoCreado = turnoService.createFromDTO(turnoDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(TurnoDTO.fromEntity(turnoCreado));
        } catch (IllegalStateException err) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception err) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/{turnoId}")
    public ResponseEntity<TurnoDTO> updateTurnoById(@PathVariable Long turnoId, @RequestBody TurnoDTO turnoDTO) {
        try {
            Turno turno = turnoService.updateFromDTO(turnoId, turnoDTO);
            return ResponseEntity.ok(TurnoDTO.fromEntity(turno));
        } catch (IllegalArgumentException err) {
            return ResponseEntity.notFound().build();
        } catch (Exception err) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @DeleteMapping("/{turnoId}/cancelar")
    public ResponseEntity<?> cancelarTurno(@PathVariable Long turnoId) {
        try {
            Turno turnoCancelado = turnoService.cancelarTurno(turnoId);
            return ResponseEntity.ok(TurnoDTO.fromEntity(turnoCancelado));
        } catch (IllegalArgumentException err) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException err) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new com.turnosmedicos.responses.ErrorResponse("Error", err.getMessage()));
        } catch (Exception err) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/{turnoId}/reasignar")
    public ResponseEntity<?> reasignarTurno(
            @PathVariable Long turnoId,
            @RequestParam Long nuevoTurnoId) {
        try {
            Turno turnoReasignado = turnoService.reasignarTurno(turnoId, nuevoTurnoId);
            return ResponseEntity.ok(TurnoDTO.fromEntity(turnoReasignado));
        } catch (IllegalArgumentException err) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new com.turnosmedicos.responses.ErrorResponse("Turno no encontrado", err.getMessage()));
        } catch (IllegalStateException err) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new com.turnosmedicos.responses.ErrorResponse("Error en la reasignación", err.getMessage()));
        } catch (Exception err) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new com.turnosmedicos.responses.ErrorResponse("Error interno", err.getMessage()));
        }
    }
}


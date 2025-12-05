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

import com.turnosmedicos.dto.MedicoDTO;
import com.turnosmedicos.dto.TurnoDTO;
import com.turnosmedicos.models.Medico;
import com.turnosmedicos.services.MedicoService;

@RestController
@RequestMapping("/api/medicos")
public class MedicoController {

    @Autowired
    private MedicoService medicoService;

    @GetMapping
    public ResponseEntity<List<MedicoDTO>> getAllMedicos() {
        try {
            List<MedicoDTO> medicos = medicoService.findAll()
                    .stream()
                    .map(MedicoDTO::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(medicos);
        } catch (Exception err) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{medicoId}")
    public ResponseEntity<MedicoDTO> getMedicoById(@PathVariable Long medicoId) {
        try {
            Medico medico = medicoService.findById(medicoId);
            return ResponseEntity.ok(MedicoDTO.fromEntity(medico));
        } catch (IllegalArgumentException err) {
            return ResponseEntity.notFound().build();
        } catch (Exception err) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/create")
    public ResponseEntity<MedicoDTO> createMedico(@RequestBody MedicoDTO medicoDTO) {
        try {
            Medico medicoCreado = medicoService.createFromDTO(medicoDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(MedicoDTO.fromEntity(medicoCreado));
        } catch (IllegalStateException err) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception err) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/{medicoId}")
    public ResponseEntity<MedicoDTO> updateMedicoById(@PathVariable Long medicoId, @RequestBody MedicoDTO medicoDTO) {
        try {
            Medico medico = medicoService.updateFromDTO(medicoId, medicoDTO);
            return ResponseEntity.ok(MedicoDTO.fromEntity(medico));
        } catch (IllegalArgumentException err) {
            return ResponseEntity.notFound().build();
        } catch (Exception err) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @DeleteMapping("/{medicoId}")
    public ResponseEntity<Void> deleteById(@PathVariable Long medicoId) {
        try {
            medicoService.deleteById(medicoId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException err) {
            return ResponseEntity.notFound().build();
        } catch (Exception err) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{id}/turnos")
    public List<TurnoDTO> obtenerTurnosMedico(@PathVariable Long id) {
        return medicoService.obtenerTurnos(id)
                .stream()
                .map(TurnoDTO::fromEntity)
                .toList();
    }


}

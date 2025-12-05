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

import com.turnosmedicos.dto.EspecialidadDTO;
import com.turnosmedicos.models.Especialidad;
import com.turnosmedicos.services.EspecialidadService;

@RestController
@RequestMapping("/api/especialidades")
public class EspecialidadController {

    @Autowired
    private EspecialidadService especialidadService;

    @GetMapping
    public ResponseEntity<List<EspecialidadDTO>> getAllEspecialidades() {
        try {
            List<EspecialidadDTO> especialidades = especialidadService.findAll()
                    .stream()
                    .map(EspecialidadDTO::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(especialidades);
        } catch (Exception err) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{especialidadId}")
    public ResponseEntity<EspecialidadDTO> getEspecialidadById(@PathVariable Long especialidadId) {
        try {
            Especialidad especialidad = especialidadService.findById(especialidadId);
            return ResponseEntity.ok(EspecialidadDTO.fromEntity(especialidad));
        } catch (IllegalArgumentException err) {
            return ResponseEntity.notFound().build();
        } catch (Exception err) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/create")
    public ResponseEntity<EspecialidadDTO> createEspecialidad(@RequestBody EspecialidadDTO especialidadDTO) {
        try {
            Especialidad especialidadCreada = especialidadService.save(especialidadDTO.toEntity());
            return ResponseEntity.status(HttpStatus.CREATED).body(EspecialidadDTO.fromEntity(especialidadCreada));
        } catch (IllegalStateException err) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception err) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/{especialidadId}")
    public ResponseEntity<EspecialidadDTO> updateEspecialidadById(@PathVariable Long especialidadId,
            @RequestBody EspecialidadDTO especialidadDTO) {
        try {
            Especialidad especialidadActualizada = especialidadDTO.toEntity();
            especialidadActualizada.setId(especialidadId);
            Especialidad especialidad = especialidadService.update(especialidadId, especialidadActualizada);
            return ResponseEntity.ok(EspecialidadDTO.fromEntity(especialidad));
        } catch (IllegalArgumentException err) {
            return ResponseEntity.notFound().build();
        } catch (Exception err) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @DeleteMapping("/{especialidadId}")
    public ResponseEntity<Void> deleteById(@PathVariable Long especialidadId) {
        try {
            especialidadService.deleteById(especialidadId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException err) {
            return ResponseEntity.notFound().build();
        } catch (Exception err) {
            return ResponseEntity.internalServerError().build();
        }
    }
}

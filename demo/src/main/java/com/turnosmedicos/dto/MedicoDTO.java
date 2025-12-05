package com.turnosmedicos.dto;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import com.turnosmedicos.models.Especialidad;
import com.turnosmedicos.models.Medico;

public class MedicoDTO {

    private Long id;
    private String nombre;
    private String matricula;
    private LocalDateTime createdAt;
    private List<Long> especialidadIds;

    public MedicoDTO() {
        super();
    }

    public MedicoDTO(Long id, String nombre, String matricula, LocalDateTime createdAt, List<Long> especialidadIds) {
        this.id = id;
        this.nombre = nombre;
        this.matricula = matricula;
        this.createdAt = createdAt;
        this.especialidadIds = especialidadIds;
    }

    public static MedicoDTO fromEntity(Medico medico) {
        if (medico == null) {
            return null;
        }
        List<Long> especialidades = medico.getEspecialidades() == null
                ? Collections.emptyList()
                : medico.getEspecialidades()
                        .stream()
                        .map(Especialidad::getId)
                        .collect(Collectors.toList());
        return new MedicoDTO(
                medico.getId(),
                medico.getNombre(),
                medico.getMatricula(),
                medico.getCreatedAt(),
                especialidades);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<Long> getEspecialidadIds() {
        return especialidadIds;
    }

    public void setEspecialidadIds(List<Long> especialidadIds) {
        this.especialidadIds = especialidadIds;
    }
}


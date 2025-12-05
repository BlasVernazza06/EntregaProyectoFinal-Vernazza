package com.turnosmedicos.dto;

import com.turnosmedicos.models.Especialidad;

public class EspecialidadDTO {

    private Long id;
    private String nombre;
    private String descripcion;

    public EspecialidadDTO() {
        super();
    }

    public EspecialidadDTO(Long id, String nombre, String descripcion) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public static EspecialidadDTO fromEntity(Especialidad especialidad) {
        if (especialidad == null) {
            return null;
        }
        return new EspecialidadDTO(
                especialidad.getId(),
                especialidad.getNombre(),
                especialidad.getDescripcion());
    }

    public Especialidad toEntity() {
        Especialidad especialidad = new Especialidad();
        especialidad.setId(id);
        especialidad.setNombre(nombre);
        especialidad.setDescripcion(descripcion);
        return especialidad;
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

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}


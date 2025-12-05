package com.turnosmedicos.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity; // -> Hibernate
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "medico")
public class Medico {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY) // Autoincremental
	private Long id;
	
	@Column(name ="nombre", nullable = false)
	private String nombre;
	
	@Column(name ="matricula", nullable = false, unique = true)
	private String matricula;

	private LocalDateTime createdAt;	

	@ManyToMany(mappedBy = "medicos", fetch = FetchType.EAGER)
	private List<Especialidad> especialidades = new ArrayList<>();

	

	// Constructor vacío (requerido por JPA)
    public Medico() {
        super();
    }

    // Constructor con datos básicos
    public Medico(String nombre, String matricula) {
        super();
        this.nombre = nombre;
        this.matricula = matricula;
        this.createdAt = LocalDateTime.now();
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

	public List<Especialidad> getEspecialidades() {
        return especialidades;
    }

    public void setEspecialidades(List<Especialidad> especialidades){
        this.especialidades = especialidades;
    }
	
}
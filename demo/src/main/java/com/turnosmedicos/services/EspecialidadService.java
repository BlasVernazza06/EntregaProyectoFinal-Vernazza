package com.turnosmedicos.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.turnosmedicos.models.Especialidad;
import com.turnosmedicos.repository.EspecialidadRepository;

@Service
public class EspecialidadService {

    @Autowired
    private EspecialidadRepository especialidadRepository;

    public List<Especialidad> findAll() {
        return especialidadRepository.findAll();
    }

    public Especialidad findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El id de especialidad no puede ser nulo");
        }
        return especialidadRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Especialidad no encontrada"));
    }

    public Especialidad save(Especialidad especialidad) {
        return especialidadRepository.save(especialidad);
    }

    public Especialidad update(Long id, Especialidad especialidadActualizada) {
        if (id == null) {
            throw new IllegalArgumentException("El id de especialidad no puede ser nulo");
        }
        if (especialidadActualizada == null) {
            throw new IllegalArgumentException("Los datos de la especialidad no pueden ser nulos");
        }
        Especialidad especialidad = findById(id);
        especialidad.setNombre(especialidadActualizada.getNombre());
        especialidad.setDescripcion(especialidadActualizada.getDescripcion());
        especialidad.setMedicos(especialidadActualizada.getMedicos());
        return especialidadRepository.save(especialidad);
    }

    public void deleteById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El id de especialidad no puede ser nulo");
        }
        if (!especialidadRepository.existsById(id)) {
            throw new IllegalArgumentException("Especialidad no encontrada");
        }
        especialidadRepository.deleteById(id);
    }
}

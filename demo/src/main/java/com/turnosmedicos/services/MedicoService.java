package com.turnosmedicos.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.turnosmedicos.dto.MedicoDTO;
import com.turnosmedicos.models.Especialidad;
import com.turnosmedicos.models.Medico;
import com.turnosmedicos.models.Turno;
import com.turnosmedicos.repository.EspecialidadRepository;
import com.turnosmedicos.repository.MedicoRepository;
import com.turnosmedicos.repository.TurnoRepository;

@Service
public class MedicoService {

    private final MedicoRepository medicoRepository;
    private final TurnoRepository turnoRepository;

    public MedicoService(
            MedicoRepository medicoRepository,
            TurnoRepository turnoRepository
    ) {
        this.medicoRepository = medicoRepository;
        this.turnoRepository = turnoRepository;
    }
    @Autowired
    private EspecialidadRepository especialidadRepository;


    public List<Medico> findAll() {
        return medicoRepository.findAll();
    }

    public Medico findById(Long id) {
        return medicoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Médico no encontrado con ID: " + id));
    }

    public Medico createFromDTO(MedicoDTO medicoDTO) {
        // Verificar si ya existe un médico con esa matrícula
        if (medicoRepository.findByMatricula(medicoDTO.getMatricula()).isPresent()) {
            throw new IllegalStateException("Ya existe un médico con la matrícula: " + medicoDTO.getMatricula());
        }

        Medico medico = new Medico();
        medico.setNombre(medicoDTO.getNombre());
        medico.setMatricula(medicoDTO.getMatricula());
        medico.setCreatedAt(LocalDateTime.now());

        // Asociar especialidades si existen
        if (medicoDTO.getEspecialidadIds() != null && !medicoDTO.getEspecialidadIds().isEmpty()) {
            List<Especialidad> especialidades = medicoDTO.getEspecialidadIds().stream()
                    .map(id -> especialidadRepository.findById(id)
                            .orElseThrow(() -> new IllegalArgumentException("Especialidad no encontrada con ID: " + id)))
                    .collect(Collectors.toList());
            medico.setEspecialidades(especialidades);
        }

        return medicoRepository.save(medico);
    }

    public Medico updateFromDTO(Long id, MedicoDTO medicoDTO) {
        Medico medico = findById(id);

        if (medicoDTO.getNombre() != null) {
            medico.setNombre(medicoDTO.getNombre());
        }
        if (medicoDTO.getMatricula() != null) {
            medico.setMatricula(medicoDTO.getMatricula());
        }

        // Actualizar especialidades si se proporcionan
        if (medicoDTO.getEspecialidadIds() != null) {
            List<Especialidad> especialidades = medicoDTO.getEspecialidadIds().stream()
                    .map(especialidadId -> especialidadRepository.findById(especialidadId)
                            .orElseThrow(() -> new IllegalArgumentException(
                                    "Especialidad no encontrada con ID: " + especialidadId)))
                    .collect(Collectors.toList());
            medico.setEspecialidades(especialidades);
        }

        return medicoRepository.save(medico);
    }

    public void deleteById(Long id) {
        if (!medicoRepository.existsById(id)) {
            throw new IllegalArgumentException("Médico no encontrado con ID: " + id);
        }
        medicoRepository.deleteById(id);
    }

    public List<Turno> obtenerTurnos(Long medicoId) {

        // Verificar que el médico exista
        Medico medico = medicoRepository.findById(medicoId)
                .orElseThrow(() -> new IllegalArgumentException("El médico no existe"));

        // Buscar los turnos del médico
        return turnoRepository.findByMedicoId(medicoId);
    }
}
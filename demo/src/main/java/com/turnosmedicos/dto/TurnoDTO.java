package com.turnosmedicos.dto;

import java.time.LocalDateTime;

import com.turnosmedicos.models.Turno;

public class TurnoDTO {
    private Long id;
    private LocalDateTime fechaHora;
    private LocalDateTime fechaCreacion;
    private String motivo;
    private String estado;
    private Long pacienteId;
    private Long medicoId;
    private String pacienteNombre;
    private String medicoNombre;

    // getters y setters omitted for brevity (crear todos)

    public static TurnoDTO fromEntity(Turno t) {
        TurnoDTO dto = new TurnoDTO();
        dto.setId(t.getId());
        dto.setFechaHora(t.getFechaHora());
        dto.setFechaCreacion(t.getFechaHora());
        dto.setMotivo(t.getMotivo());
        dto.setEstado(t.getEstado());
        dto.setPacienteId(t.getPaciente().getId());
        dto.setMedicoId(t.getMedico().getId());
        dto.setPacienteNombre(t.getPaciente().getNombre());
        dto.setMedicoNombre(t.getMedico().getNombre());
        return dto;
    }

    // getters y setters (generarlos)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Long getPacienteId() { return pacienteId; }
    public void setPacienteId(Long pacienteId) { this.pacienteId = pacienteId; }
    public Long getMedicoId() { return medicoId; }
    public void setMedicoId(Long medicoId) { this.medicoId = medicoId; }
    public String getPacienteNombre() { return pacienteNombre; }
    public void setPacienteNombre(String pacienteNombre) { this.pacienteNombre = pacienteNombre; }
    public String getMedicoNombre() { return medicoNombre; }
    public void setMedicoNombre(String medicoNombre) { this.medicoNombre = medicoNombre; }
}

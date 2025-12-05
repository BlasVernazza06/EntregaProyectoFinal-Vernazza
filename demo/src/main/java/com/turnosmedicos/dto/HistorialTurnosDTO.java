package com.turnosmedicos.dto;

import java.util.List;

public class HistorialTurnosDTO {
    private List<TurnoDTO> turnosFuturos;
    private List<TurnoDTO> turnosPasados;

    public HistorialTurnosDTO() {
        super();
    }

    public HistorialTurnosDTO(List<TurnoDTO> turnosFuturos, List<TurnoDTO> turnosPasados) {
        this.turnosFuturos = turnosFuturos;
        this.turnosPasados = turnosPasados;
    }

    public List<TurnoDTO> getTurnosFuturos() {
        return turnosFuturos;
    }

    public void setTurnosFuturos(List<TurnoDTO> turnosFuturos) {
        this.turnosFuturos = turnosFuturos;
    }

    public List<TurnoDTO> getTurnosPasados() {
        return turnosPasados;
    }

    public void setTurnosPasados(List<TurnoDTO> turnosPasados) {
        this.turnosPasados = turnosPasados;
    }
}


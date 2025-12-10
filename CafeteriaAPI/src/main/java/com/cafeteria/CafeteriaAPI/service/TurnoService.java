package com.cafeteria.CafeteriaAPI.service;

import com.cafeteria.CafeteriaAPI.dto.ReporteTurnoDTO;
import com.cafeteria.CafeteriaAPI.model.Turno;

import java.util.List;
import java.util.Optional;

public interface TurnoService {

    /**
     * Abre un nuevo turno para un cajero.
     * @param idCajero El ID del usuario (cajero) que abre el turno.
     * @return El turno creado.
     * @throws TurnoException si el cajero ya tiene un turno abierto.
     */
    Turno abrirTurno(Integer idCajero);

    /**
     * Cierra un turno existente.
     * @param idTurno El ID del turno a cerrar.
     * @return El turno actualizado (cerrado).
     * @throws TurnoException si el turno no se encuentra o ya está cerrado.
     */
    Turno cerrarTurno(Integer idTurno);
    ReporteTurnoDTO getReporteTurno(Integer idTurno);
    Optional<Turno> getTurnoActivo(String usernameCajero);
    List<Turno> obtenerTodosTurnosActivos();
}
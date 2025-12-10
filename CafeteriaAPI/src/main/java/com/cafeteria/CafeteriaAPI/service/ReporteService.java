package com.cafeteria.CafeteriaAPI.service;

import com.cafeteria.CafeteriaAPI.dto.ReporteGeneralDTO;
import java.time.LocalDate;

public interface ReporteService {

    /**
     * Genera un reporte de ventas para un rango de fechas específico.
     */
    ReporteGeneralDTO getReporteVentas(LocalDate fechaInicio, LocalDate fechaFin);
}
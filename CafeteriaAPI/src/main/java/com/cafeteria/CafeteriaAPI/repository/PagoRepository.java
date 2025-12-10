package com.cafeteria.CafeteriaAPI.repository;

import com.cafeteria.CafeteriaAPI.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime; // <-- Importa
import java.util.List; // <-- Importa

public interface PagoRepository extends JpaRepository<Pago, Integer> {

    // --- AÑADE ESTE MÉTODO ---
    /**
     * Busca todos los pagos realizados entre dos marcas de tiempo.
     * Spring Data JPA entenderá "Between" y creará la consulta SQL (WHERE fecha_pago BETWEEN ? AND ?)
     */
    List<Pago> findAllByFechaPagoBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
}
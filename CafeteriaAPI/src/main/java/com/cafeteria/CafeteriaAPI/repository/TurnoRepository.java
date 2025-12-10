// En: com.cafeteria.CafeteriaAPI.repository.TurnoRepository

package com.cafeteria.CafeteriaAPI.repository;

import com.cafeteria.CafeteriaAPI.model.Turno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional; // <-- Asegúrate de importar Optional

public interface TurnoRepository extends JpaRepository<Turno, Integer> {

    // --- AÑADE ESTE MÉTODO ---
    /**
     * Busca un turno por el ID del cajero y el estado.
     * Usamos "findFirst" por si acaso (aunque no debería) hay más de uno.
     */
    Optional<Turno> findFirstByCajeroIdUsuarioAndEstado(Integer idUsuario, String estado);
    List<Turno> findByEstado(String estado);

}
package com.cafeteria.CafeteriaAPI.repository;

import com.cafeteria.CafeteriaAPI.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List; // Importa List

// JpaRepository<Entidad, TipoDeDatoDelID>
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    // Spring Data JPA creará automáticamente un método para
    // buscar todos los productos que estén disponibles (o no disponibles).
    // Esto será útil para el ROL_CAJA (solo ve disponibles)
    // y el ROL_ADMIN (ve todos).
    List<Producto> findByDisponible(boolean disponible);
}
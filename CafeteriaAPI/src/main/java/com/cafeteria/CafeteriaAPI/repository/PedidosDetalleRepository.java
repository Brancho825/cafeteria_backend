package com.cafeteria.CafeteriaAPI.repository;

import com.cafeteria.CafeteriaAPI.model.PedidosDetalle;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidosDetalleRepository extends JpaRepository<PedidosDetalle, Integer> {
}
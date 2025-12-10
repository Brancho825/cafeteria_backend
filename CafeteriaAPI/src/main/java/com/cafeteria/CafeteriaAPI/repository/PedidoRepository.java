package com.cafeteria.CafeteriaAPI.repository;

import com.cafeteria.CafeteriaAPI.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List; // <-- Importa List

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    // --- AÑADE ESTOS DOS MÉTODOS ---

    /**
     * Busca todos los pedidos que coincidan con un estado específico.
     * (Ej. "PENDIENTE")
     */
    List<Pedido> findByEstado(String estado);

    /**
     * Busca todos los pedidos que coincidan con una lista de estados.
     * (Ej. ["PENDIENTE", "PREPARADO"])
     */
    List<Pedido> findByEstadoIn(List<String> estados);
    List<Pedido> findAllByFechaCreacionBetween(LocalDateTime inicio, LocalDateTime fin);
}
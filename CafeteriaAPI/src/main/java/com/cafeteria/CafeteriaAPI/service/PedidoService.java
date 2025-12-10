package com.cafeteria.CafeteriaAPI.service;

import com.cafeteria.CafeteriaAPI.dto.ComprobanteDTO;
import com.cafeteria.CafeteriaAPI.dto.PagoRequestDTO;
import com.cafeteria.CafeteriaAPI.dto.PedidoRequestDTO;
import com.cafeteria.CafeteriaAPI.model.Pedido;
import java.util.List; // <-- Importa List

public interface PedidoService {

    Pedido crearPedido(PedidoRequestDTO request, String usernameCajero);

    // --- AÑADE ESTOS DOS MÉTODOS ---

    /**
     * Obtiene una lista de pedidos filtrados por un estado.
     */
    List<Pedido> getPedidosByEstado(String estado);

    /**
     * Obtiene una lista de pedidos filtrados por una lista de estados.
     */
    List<Pedido> getPedidosByEstados(List<String> estados);

    /**
     * Marca un pedido como PREPARADO.
     * @param idPedido El ID del pedido a actualizar.
     * @return El pedido actualizado.
     */
    Pedido marcarComoPreparado(Integer idPedido);
    /**
     * Registra el pago de un pedido.
     * @param idPedido El ID del pedido a pagar.
     * @param pagoRequest DTO con la información del pago.
     * @return El pedido actualizado a "PAGADO".
     */
    ComprobanteDTO registrarPago(Integer idPedido, PagoRequestDTO pagoRequest);
}
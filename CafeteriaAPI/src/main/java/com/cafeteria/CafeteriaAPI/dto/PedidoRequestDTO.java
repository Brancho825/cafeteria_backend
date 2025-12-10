package com.cafeteria.CafeteriaAPI.dto;

import lombok.Data;
import java.util.List;

@Data
public class PedidoRequestDTO {
    private String nombreCliente;
    private List<ItemPedidoDTO> items; // Una lista de los DTO que acabamos de crear
    private String metodoPago; // "QR" o null/CAJA
}
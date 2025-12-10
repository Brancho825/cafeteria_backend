package com.cafeteria.CafeteriaAPI.dto;

import lombok.Data;

@Data // Anotación de Lombok para getters y setters
public class ItemPedidoDTO {
    private Integer idProducto;
    private int cantidad;
    private String observaciones;
}
package com.cafeteria.CafeteriaAPI.dto;

import lombok.Data;

@Data
public class PagoRequestDTO {
    // Solo necesitamos saber el método. El monto lo tomaremos del pedido.
    private String metodoPago;

    // Datos para Facturación
    private String tipoComprobante; // "BOLETA" o "FACTURA"
    private String ruc;
    private String razonSocial;
}
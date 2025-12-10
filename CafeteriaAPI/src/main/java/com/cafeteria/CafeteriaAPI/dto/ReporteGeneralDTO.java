package com.cafeteria.CafeteriaAPI.dto;

import com.cafeteria.CafeteriaAPI.model.Pedido;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReporteGeneralDTO {
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private int totalPedidosPagados;
    private BigDecimal ventasTotales;
    // Podríamos añadir más detalles aquí, como desglose por método de pago.
    private List<Pedido> listaVentas;
}
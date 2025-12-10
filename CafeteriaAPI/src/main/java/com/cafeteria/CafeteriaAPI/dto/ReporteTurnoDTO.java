package com.cafeteria.CafeteriaAPI.dto;

import com.cafeteria.CafeteriaAPI.model.Pedido;
import com.cafeteria.CafeteriaAPI.model.Turno;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class ReporteTurnoDTO {
    private Turno turnoInfo;
    private int totalPedidos;
    private BigDecimal ventasTotales;
    private Map<String, BigDecimal> desgloseMetodoPago;

    // --- ¡NUEVO! La lista detallada de ventas ---
    private List<Pedido> listaVentas;
}
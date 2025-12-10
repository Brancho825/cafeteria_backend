package com.cafeteria.CafeteriaAPI.dto;

import com.cafeteria.CafeteriaAPI.model.Pedido;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.Map; // <-- Importante

@Data
@AllArgsConstructor
public class ComprobanteDTO {
    // Cambiamos el tipo para evitar el error de serialización
    private Map<String, String> infoCafeteria;
    private Pedido pedidoPagado;
}
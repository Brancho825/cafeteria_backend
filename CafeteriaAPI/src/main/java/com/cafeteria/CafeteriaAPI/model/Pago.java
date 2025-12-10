package com.cafeteria.CafeteriaAPI.model;

import com.fasterxml.jackson.annotation.JsonIgnore; // 1. IMPORTA ESTO
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "pagos")
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPago;

    // --- 2. AGREGA @JsonIgnore AQUÍ ---
    // Rompe el ciclo: Pedido -> Pago -> Pedido
    @OneToOne
    @JoinColumn(name = "id_pedido", nullable = false, unique = true)
    @JsonIgnore
    private Pedido pedido;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Column(name = "metodo_pago", nullable = false, length = 50)
    private String metodoPago;

    @Column(name = "fecha_pago", nullable = false)
    private LocalDateTime fechaPago = LocalDateTime.now();
}
package com.cafeteria.CafeteriaAPI.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
// (No necesitamos JsonIgnore aquí, queremos ver los detalles al pedir el pedido)

@Data
@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPedido;

    // Aquí NO ponemos JsonIgnore porque queremos saber de qué turno es
    @ManyToOne
    @JoinColumn(name = "id_turno", nullable = false)
    private Turno turno;

    @Column(name = "nombre_cliente", nullable = false, length = 255)
    private String nombreCliente;

    @Column(nullable = false, length = 50)
    private String estado;

    @Column(name = "metodo_pago", length = 50)
    private String metodoPago; // "QR", "CAJA", etc.

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PedidosDetalle> detalles;

    @OneToOne(mappedBy = "pedido", cascade = CascadeType.ALL)
    private Pago pago;

    // --- DATOS DE FACTURACIÓN ---
    @Column(name = "tipo_comprobante", length = 20)
    private String tipoComprobante; // "BOLETA", "FACTURA"

    @Column(name = "ruc", length = 11)
    private String ruc;

    @Column(name = "razon_social", length = 255)
    private String razonSocial;
}
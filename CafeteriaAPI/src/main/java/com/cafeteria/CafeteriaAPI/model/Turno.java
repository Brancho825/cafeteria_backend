package com.cafeteria.CafeteriaAPI.model;

import com.fasterxml.jackson.annotation.JsonIgnore; // 1. IMPORTA ESTO
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "turnos")
public class Turno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTurno;

    @ManyToOne
    @JoinColumn(name = "id_cajero", nullable = false)
    private Usuario cajero;

    @Column(nullable = false)
    private LocalDateTime fechaApertura;

    private LocalDateTime fechaCierre;

    @Column(nullable = false, length = 50)
    private String estado;

    // --- 2. AGREGA @JsonIgnore AQUÍ ---
    // Esto evita el bucle: Turno -> Pedidos -> Turno...
    @OneToMany(mappedBy = "turno")
    @JsonIgnore
    private List<Pedido> pedidos;
}
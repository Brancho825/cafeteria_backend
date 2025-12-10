package com.cafeteria.CafeteriaAPI.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.Set;

@Data
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idUsuario;

    @Column(length = 100, nullable = false, unique = true)
    private String username;

    @Column(length = 255, nullable = false)
    private String password;

    @Column(name = "nombre_completo", length = 255)
    private String nombreCompleto;

    private boolean activo = true;

    // --- ¡CAMBIO IMPORTANTE AQUÍ! ---
    // Mapeamos la colección de Enums 'Rol'

    @ElementCollection(fetch = FetchType.EAGER) // Cargar roles junto con el usuario
    @CollectionTable(
            name = "usuario_roles", // Nombre de la tabla intermedia que se creará
            joinColumns = @JoinColumn(name = "id_usuario") // Columna que conecta con esta entidad
    )
    @Enumerated(EnumType.STRING) // MUY IMPORTANTE: Guarda el nombre ("ROLE_ADMIN") en lugar del número (0)
    @Column(name = "rol") // Nombre de la columna en la tabla 'usuario_roles'
    private Set<Rol> roles;
}
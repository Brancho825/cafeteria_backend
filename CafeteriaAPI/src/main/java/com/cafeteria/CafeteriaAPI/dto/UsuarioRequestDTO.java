package com.cafeteria.CafeteriaAPI.dto;

import com.cafeteria.CafeteriaAPI.model.Rol;
import lombok.Data;
import java.util.Set;

@Data
public class UsuarioRequestDTO {
    private String username;
    private String password; // Solo se usará al crear
    private String nombreCompleto;
    private Set<Rol> roles; // Los roles a asignar (ej. ["CAJA"] o ["COCINA"])
}
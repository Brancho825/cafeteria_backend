package com.cafeteria.CafeteriaAPI.service;

import com.cafeteria.CafeteriaAPI.dto.PasswordChangeDTO;
import com.cafeteria.CafeteriaAPI.dto.UsuarioRequestDTO;
import com.cafeteria.CafeteriaAPI.model.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioService {
    List<Usuario> getAllUsuarios();
    Optional<Usuario> getUsuarioById(Integer id);
    Usuario crearUsuario(UsuarioRequestDTO userDTO);
    Usuario actualizarUsuario(Integer id, UsuarioRequestDTO userDTO);
    void cambiarPassword(Integer id, PasswordChangeDTO passwordDTO);

    // --- NUEVOS MÉTODOS ---

    // 1. Para el botón de "Power" (Activar/Desactivar)
    Usuario alternarEstado(Integer id);

    // 2. Para el botón de "Basura" (Borrar de la BD)
    void eliminarUsuarioTotal(Integer id);
}
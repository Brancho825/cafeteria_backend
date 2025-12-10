package com.cafeteria.CafeteriaAPI.service.impl;

import com.cafeteria.CafeteriaAPI.dto.PasswordChangeDTO;
import com.cafeteria.CafeteriaAPI.dto.UsuarioRequestDTO;
import com.cafeteria.CafeteriaAPI.exception.PedidoException;
import com.cafeteria.CafeteriaAPI.model.Usuario;
import com.cafeteria.CafeteriaAPI.repository.UsuarioRepository;
import com.cafeteria.CafeteriaAPI.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public List<Usuario> getAllUsuarios() {
        return usuarioRepository.findAll();
    }

    @Override
    public Optional<Usuario> getUsuarioById(Integer id) {
        return usuarioRepository.findById(id);
    }

    @Override
    public Usuario crearUsuario(UsuarioRequestDTO userDTO) {
        if(usuarioRepository.findByUsername(userDTO.getUsername()).isPresent()) {
            throw new PedidoException("El username '" + userDTO.getUsername() + "' ya está en uso.");
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(userDTO.getUsername());
        usuario.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        usuario.setNombreCompleto(userDTO.getNombreCompleto());
        usuario.setRoles(userDTO.getRoles());
        usuario.setActivo(true); // Siempre nacen activos

        return usuarioRepository.save(usuario);
    }

    @Override
    public Usuario actualizarUsuario(Integer id, UsuarioRequestDTO userDTO) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new PedidoException("Usuario no encontrado con ID: " + id));

        usuario.setUsername(userDTO.getUsername());
        usuario.setNombreCompleto(userDTO.getNombreCompleto());
        usuario.setRoles(userDTO.getRoles());

        return usuarioRepository.save(usuario);
    }

    @Override
    public void cambiarPassword(Integer id, PasswordChangeDTO passwordDTO) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new PedidoException("Usuario no encontrado con ID: " + id));

        usuario.setPassword(passwordEncoder.encode(passwordDTO.getNuevaPassword()));
        usuarioRepository.save(usuario);
    }

    // ==========================================
    // NUEVA LÓGICA DE ESTADO Y ELIMINACIÓN
    // ==========================================

    @Override
    public Usuario alternarEstado(Integer id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new PedidoException("Usuario no encontrado con ID: " + id));

        // Invertimos el valor booleano (Si es true -> false, si es false -> true)
        usuario.setActivo(!usuario.isActivo());

        return usuarioRepository.save(usuario);
    }

    @Override
    public void eliminarUsuarioTotal(Integer id) {
        // Verificamos si existe antes de intentar borrar
        if (!usuarioRepository.existsById(id)) {
            throw new PedidoException("Usuario no encontrado con ID: " + id);
        }

        // Intentamos borrar. Si el usuario tiene ventas (Foreign Keys),
        // la base de datos lanzará una excepción (DataIntegrityViolationException).
        // Dejamos que esa excepción suba al Controller para manejarla allí.
        usuarioRepository.deleteById(id);
    }
}
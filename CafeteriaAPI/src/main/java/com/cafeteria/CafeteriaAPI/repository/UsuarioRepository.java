package com.cafeteria.CafeteriaAPI.repository;

import com.cafeteria.CafeteriaAPI.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional; // Importante

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    // Spring Security necesitará buscar usuarios por su 'username'
    // para el login. Spring implementa este método automáticamente
    // solo por nombrarlo correctamente ("findBy" + "Username").
    Optional<Usuario> findByUsername(String username);
}
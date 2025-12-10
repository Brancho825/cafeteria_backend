package com.cafeteria.CafeteriaAPI.config;

import com.cafeteria.CafeteriaAPI.model.Producto;
import com.cafeteria.CafeteriaAPI.model.Rol;
import com.cafeteria.CafeteriaAPI.model.Usuario;
import com.cafeteria.CafeteriaAPI.repository.ProductoRepository;
import com.cafeteria.CafeteriaAPI.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private ProductoRepository productoRepository;

    @Override
    public void run(String... args) throws Exception {

        // --- Usuarios (Admin, Caja, Cocina) ---
        if (usuarioRepository.findByUsername("admin").isEmpty()) {
            crearUsuario("admin", "admin123", "Administrador", Rol.ADMIN);
        }
        if (usuarioRepository.findByUsername("caja").isEmpty()) {
            crearUsuario("caja", "caja123", "Cajero Principal", Rol.CAJA);
        }
        if (usuarioRepository.findByUsername("cocina").isEmpty()) {
            crearUsuario("cocina", "cocina123", "Chef de Cocina", Rol.COCINA);
        }

        // --- Productos con Imágenes ---
        if (productoRepository.count() == 0) {
            crearProducto("Café Americano", "Clásico café negro intenso.", new BigDecimal("5.00"),
                    "https://cdn-icons-png.flaticon.com/512/751/751621.png"); // Icono simple o foto real

            crearProducto("Capuccino", "Espresso con leche vaporizada y espuma.", new BigDecimal("7.50"),
                    "https://cdn-icons-png.flaticon.com/512/924/924514.png");

            crearProducto("Croissant", "Croissant de mantequilla recién horneado.", new BigDecimal("4.00"),
                    "https://cdn-icons-png.flaticon.com/512/3014/3014529.png");

            crearProducto("Jugo de Naranja", "Jugo natural 100% fruta.", new BigDecimal("6.00"),
                    "https://cdn-icons-png.flaticon.com/512/2405/2405451.png");

            System.out.println(">>> Productos de prueba creados con imágenes.");
        }
    }

    private void crearUsuario(String username, String pass, String nombre, Rol rol) {
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode(pass));
        u.setNombreCompleto(nombre);
        u.setActivo(true);
        u.setRoles(Set.of(rol));
        usuarioRepository.save(u);
    }

    private void crearProducto(String nombre, String desc, BigDecimal precio, String img) {
        Producto p = new Producto();
        p.setNombre(nombre);
        p.setDescripcion(desc);
        p.setPrecio(precio);
        p.setDisponible(true);
        p.setImagenUrl(img); // Guardamos la URL
        productoRepository.save(p);
    }
}
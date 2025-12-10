package com.cafeteria.CafeteriaAPI.controller;

import com.cafeteria.CafeteriaAPI.dto.LoginRequestDTO;
import com.cafeteria.CafeteriaAPI.dto.LoginResponseDTO;
import com.cafeteria.CafeteriaAPI.jwt.JwtService; // Importa tu JwtService
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth") // La URL base que dejamos pública en SecurityConfig
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsService userDetailsService; // El bean que ya creamos en SecurityConfig

    @Autowired
    private JwtService jwtService; // El motor de tokens que acabamos de crear

    /**
     * Endpoint para el login.
     * Recibe username y password, devuelve un token JWT.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO loginRequest) {
        try {
            // 1. Autenticar al usuario
            // Esto usa el 'userDetailsService' y 'passwordEncoder' automáticamente
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            // 2. Si la autenticación fue exitosa, obtener los detalles del usuario
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            // 3. Generar el token JWT
            String token = jwtService.generateToken(userDetails);

            // 4. Devolver el token en la respuesta
            return ResponseEntity.ok(new LoginResponseDTO(token));

        } catch (Exception e) {
            // Si la autenticación falla (ej. contraseña incorrecta)
            return ResponseEntity.status(401).body("Error de autenticación: " + e.getMessage());
        }
    }
}
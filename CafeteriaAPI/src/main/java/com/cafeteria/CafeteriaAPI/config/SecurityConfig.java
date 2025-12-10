package com.cafeteria.CafeteriaAPI.config;

import com.cafeteria.CafeteriaAPI.jwt.JwtAuthFilter;
import com.cafeteria.CafeteriaAPI.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// --- Imports para CORS ---
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;
import static org.springframework.security.config.Customizer.withDefaults; // <-- Importante
// --- Fin Imports CORS ---

import java.util.stream.Collectors;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private UsuarioRepository usuarioRepository;

    // --- BEAN 1: EL ENCRIPTADOR DE CONTRASEÑAS ---
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // --- BEAN 2: EL BUSCADOR DE USUARIOS (UserDetailsService) ---
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            var usuario = usuarioRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
            var authorities = usuario.getRoles()
                    .stream()
                    .map(rol -> new SimpleGrantedAuthority("ROLE_" + rol.name()))
                    .collect(Collectors.toList());
            return new User(usuario.getUsername(), usuario.getPassword(), authorities);
        };
    }

    // --- BEAN 3: EL GESTOR DE AUTENTICACIÓN ---
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    // --- BEAN 4: CONFIGURACIÓN DE CORS ---
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Define el origen de tu app React (¡IMPORTANTE! usa tu puerto de Vite)
        // ...
        configuration.setAllowedOrigins(Arrays.asList(
                "http://localhost:4200",         // Permite localhost
                "http://192.168.18.59:4200"      // Permite la IP de red
        ));
// ...
        // Define los métodos permitidos
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // Define las cabeceras permitidas (incluyendo Authorization para JWT)
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));

        // Permite que el navegador envíe credenciales (cookies, etc.)
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // Aplica esta config a TODAS las rutas
        return source;
    }

    // --- BEAN 5: EL FILTRO DE SEGURIDAD (ACTUALIZADO) ---
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) throws Exception {

        http
                // --- ¡CAMBIO AQUÍ! APLICA LA CONFIG DE CORS ---
                .cors(withDefaults()) // Activa la configuración del Bean 'corsConfigurationSource'

                // 1. Desactivar CSRF
                .csrf(csrf -> csrf.disable())

                // 2. Definir reglas de autorización
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/login").permitAll()
                        .requestMatchers("/api/pedidos/kiosco").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/productos").permitAll() // <--
                                                                                                                // Permitir
                                                                                                                // ver
                                                                                                                // productos
                        .anyRequest().authenticated())

                // 3. Configurar el manejo de sesión como STATELESS
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 4. Añadir nuestro filtro JWT
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
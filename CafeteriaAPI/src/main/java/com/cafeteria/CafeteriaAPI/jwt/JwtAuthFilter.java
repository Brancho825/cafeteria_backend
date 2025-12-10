package com.cafeteria.CafeteriaAPI.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component // Le dice a Spring que esta es una clase gestionada
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserDetailsService userDetailsService; // El bean de SecurityConfig

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;

        // 1. Si no hay token, o no empieza con "Bearer ", pasamos al siguiente filtro
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Extraer el token (quitando "Bearer ")
        jwt = authHeader.substring(7);

        try {
            // 3. Extraer el username del token
            username = jwtService.extractUsername(jwt);

            // 4. Si tenemos username Y el usuario no está "ya logueado" en el contexto
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // 5. Cargar los detalles del usuario desde nuestra base de datos
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

                // 6. Validar el token (compara el token con los detalles del usuario)
                if (jwtService.validateToken(jwt, userDetails)) {

                    // 7. ¡Token válido! Creamos la autenticación
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null, // No se necesitan credenciales (password) aquí
                            userDetails.getAuthorities()
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // 8. Establecemos al usuario como "autenticado" en el contexto de seguridad
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            // Si el token es inválido (expirado, firma incorrecta), no hacemos nada
            // y el usuario simplemente no será autenticado.
        }

        // 9. Pasamos la petición (autenticada o no) al siguiente filtro
        filterChain.doFilter(request, response);
    }
}
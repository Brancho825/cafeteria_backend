package com.cafeteria.CafeteriaAPI.controller;

import com.cafeteria.CafeteriaAPI.dto.ReporteTurnoDTO;
import com.cafeteria.CafeteriaAPI.model.Rol;
import com.cafeteria.CafeteriaAPI.model.Turno;
import com.cafeteria.CafeteriaAPI.service.TurnoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

// Importamos la excepción para el manejo de errores
import com.cafeteria.CafeteriaAPI.exception.TurnoException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/turnos")
public class TurnoController {

    @Autowired
    private TurnoService turnoService;

    // Inyectamos el repositorio de usuarios para buscar al cajero por su username
    @Autowired
    private com.cafeteria.CafeteriaAPI.repository.UsuarioRepository usuarioRepository;

    /**
     * Endpoint para ABRIR un turno.
     * Solo accesible por usuarios con rol CAJA.
     */
    @PostMapping("/abrir")
    @PreAuthorize("hasRole('CAJA')")
    public ResponseEntity<?> abrirTurno(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            // @AuthenticationPrincipal nos da los detalles del usuario logueado
            String username = userDetails.getUsername();

            // Buscamos nuestro 'Usuario' a partir del username de Spring
            Integer idCajero = usuarioRepository.findByUsername(username)
                    .orElseThrow(() -> new TurnoException("Error al identificar al cajero."))
                    .getIdUsuario();

            Turno turnoAbierto = turnoService.abrirTurno(idCajero);
            return ResponseEntity.ok(turnoAbierto);

        } catch (TurnoException e) {
            // Si el servicio lanza nuestra excepción, la devolvemos como 400 Bad Request
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Endpoint para CERRAR un turno.
     * Solo accesible por usuarios con rol CAJA.
     */
    @PostMapping("/cerrar/{idTurno}")
    @PreAuthorize("hasRole('CAJA')")
    public ResponseEntity<?> cerrarTurno(@PathVariable Integer idTurno) {
        try {
            // 1. Primero cerramos el turno (lógica existente)
            turnoService.cerrarTurno(idTurno);

            // 2. Inmediatamente generamos el reporte de ese turno
            ReporteTurnoDTO reporte = turnoService.getReporteTurno(idTurno);

            // 3. Devolvemos el reporte
            return ResponseEntity.ok(reporte);

        } catch (TurnoException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    /**
     * Endpoint para que CAJA obtenga el reporte de un turno.
     */
    @GetMapping("/{idTurno}/reporte")
    @PreAuthorize("hasRole('CAJA')")
    public ResponseEntity<?> getReporteDelTurno(@PathVariable Integer idTurno) {
        try {
            ReporteTurnoDTO reporte = turnoService.getReporteTurno(idTurno);
            return ResponseEntity.ok(reporte);
        } catch (TurnoException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    // --- AÑADE ESTE ENDPOINT ---
    @GetMapping("/activo")
    @PreAuthorize("hasRole('CAJA')")
    public ResponseEntity<?> getTurnoActivo(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            String username = userDetails.getUsername();
            Optional<Turno> turno = turnoService.getTurnoActivo(username);

            // Si se encuentra, devuelve el turno. Si no, devuelve 200 OK con null.
            return ResponseEntity.ok(turno.orElse(null));

        } catch (TurnoException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @GetMapping("/turnos-activos")
    public List<Turno> getTurnosActivos() {
        return turnoService.obtenerTodosTurnosActivos();
    }
}
package com.cafeteria.CafeteriaAPI.controller;

import com.cafeteria.CafeteriaAPI.dto.PasswordChangeDTO;
import com.cafeteria.CafeteriaAPI.dto.ReporteGeneralDTO;
import com.cafeteria.CafeteriaAPI.dto.UsuarioRequestDTO;
import com.cafeteria.CafeteriaAPI.model.Usuario;
import com.cafeteria.CafeteriaAPI.service.ReporteService;
import com.cafeteria.CafeteriaAPI.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ReporteService reporteService;

    // --- CRUD DE USUARIOS ---

    @GetMapping("/usuarios")
    public List<Usuario> getAllUsuarios() {
        return usuarioService.getAllUsuarios();
    }

    @PostMapping("/usuarios")
    public Usuario crearUsuario(@RequestBody UsuarioRequestDTO userDTO) {
        return usuarioService.crearUsuario(userDTO);
    }

    @PutMapping("/usuarios/{id}")
    public Usuario actualizarUsuario(@PathVariable Integer id, @RequestBody UsuarioRequestDTO userDTO) {
        return usuarioService.actualizarUsuario(id, userDTO);
    }

    @PutMapping("/usuarios/{id}/password")
    public ResponseEntity<String> cambiarPassword(@PathVariable Integer id, @RequestBody PasswordChangeDTO passwordDTO) {
        usuarioService.cambiarPassword(id, passwordDTO);
        return ResponseEntity.ok("Contraseña actualizada exitosamente.");
    }

    // ==================================================================
    // CORRECCIÓN AQUÍ: Agregamos los dos métodos nuevos
    // ==================================================================

    // 1. CAMBIAR ESTADO (Botón de Power / Soft Delete)
    @PutMapping("/usuarios/estado/{id}") // Nota la ruta: /estado/{id}
    public ResponseEntity<Usuario> cambiarEstadoUsuario(@PathVariable Integer id) {
        Usuario usuarioActualizado = usuarioService.alternarEstado(id);
        return ResponseEntity.ok(usuarioActualizado);
    }

    // 2. ELIMINAR TOTALMENTE (Botón de Basura / Hard Delete)
    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<?> eliminarUsuarioTotalmente(@PathVariable Integer id) {
        try {
            usuarioService.eliminarUsuarioTotal(id);
            return ResponseEntity.ok("Usuario eliminado permanentemente de la base de datos.");
        } catch (Exception e) {
            // Si la base de datos rechaza borrarlo (porque tiene ventas), capturamos el error
            // Retornamos un 409 CONFLICT para que Angular sepa qué mensaje mostrar
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("No se puede eliminar: El usuario tiene ventas o registros asociados. Desactívelo en su lugar.");
        }
    }

    // ==================================================================
    // REPORTES
    // ==================================================================

    /**
     * Reporte de ventas para el día de hoy.
     */
    @GetMapping("/reportes/hoy")
    public ReporteGeneralDTO getReporteHoy() {
        LocalDate hoy = LocalDate.now();
        return reporteService.getReporteVentas(hoy, hoy);
    }

    /**
     * Reporte de ventas para la semana actual.
     */
    @GetMapping("/reportes/semana-actual")
    public ReporteGeneralDTO getReporteSemanaActual() {
        LocalDate hoy = LocalDate.now();
        LocalDate inicioSemana = hoy.with(WeekFields.of(Locale.getDefault()).getFirstDayOfWeek());
        LocalDate finSemana = inicioSemana.plusDays(6);

        return reporteService.getReporteVentas(inicioSemana, finSemana);
    }

    /**
     * Reporte de ventas para el mes actual.
     */
    @GetMapping("/reportes/mes-actual")
    public ReporteGeneralDTO getReporteMesActual() {
        LocalDate hoy = LocalDate.now();
        LocalDate inicioMes = hoy.withDayOfMonth(1);
        LocalDate finMes = hoy.withDayOfMonth(hoy.lengthOfMonth());

        return reporteService.getReporteVentas(inicioMes, finMes);
    }

    /**
     * Reporte por rango
     */
    @GetMapping("/reportes/rango")
    public ReporteGeneralDTO getReportePorRango(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {

        return reporteService.getReporteVentas(inicio, fin);
    }
}
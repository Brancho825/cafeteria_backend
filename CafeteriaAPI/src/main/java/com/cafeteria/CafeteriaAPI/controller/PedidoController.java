package com.cafeteria.CafeteriaAPI.controller;

import com.cafeteria.CafeteriaAPI.dto.ComprobanteDTO;
import com.cafeteria.CafeteriaAPI.dto.PagoRequestDTO;
import com.cafeteria.CafeteriaAPI.dto.PedidoRequestDTO;
import com.cafeteria.CafeteriaAPI.exception.PedidoException;
import com.cafeteria.CafeteriaAPI.exception.ProductoException;
import com.cafeteria.CafeteriaAPI.exception.TurnoException;
import com.cafeteria.CafeteriaAPI.model.Pedido;
import com.cafeteria.CafeteriaAPI.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    /**
     * Endpoint para CREAR un nuevo pedido.
     * Solo accesible por usuarios con rol CAJA.
     */
    @PostMapping
    @PreAuthorize("hasRole('CAJA')")
    public ResponseEntity<?> crearNuevoPedido(
            @RequestBody PedidoRequestDTO pedidoRequest,
            @AuthenticationPrincipal UserDetails userDetails) {

        try {
            // Obtenemos el username del cajero logueado
            String usernameCajero = userDetails.getUsername();

            Pedido pedidoCreado = pedidoService.crearPedido(pedidoRequest, usernameCajero);

            // Devolvemos 200 OK con el pedido creado
            return ResponseEntity.ok(pedidoCreado);

        } catch (TurnoException | ProductoException e) {
            // Si el servicio lanza un error (turno no abierto, producto no disponible)
            // devolvemos 400 Bad Request con el mensaje de error.
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            // Para cualquier otro error inesperado
            return ResponseEntity.status(500).body("Error interno del servidor: " + e.getMessage());
        }
    }

    /**
     * Endpoint para crear pedidos desde el Kiosco (Público).
     * No requiere autenticación (manejado en SecurityConfig).
     */
    @PostMapping("/kiosco")
    public ResponseEntity<?> crearPedidoKiosco(@RequestBody PedidoRequestDTO pedidoRequest) {
        try {
            // Asignamos un usuario genérico para auditoría
            String username = "Kiosco";
            
            Pedido pedidoCreado = pedidoService.crearPedido(pedidoRequest, username);
            return ResponseEntity.ok(pedidoCreado);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error en Kiosco: " + e.getMessage());
        }
    }

    // --- AÑADE ESTOS ENDPOINTS ---

    /**
     * Endpoint para que COCINA y CAJA vean pedidos PENDIENTES.
     * (COCINA los ve para prepararlos, CAJA para seguirlos).
     */
    @GetMapping("/pendientes")
    @PreAuthorize("hasRole('CAJA') or hasRole('COCINA')")
    public List<Pedido> getPedidosPendientes() {
        return pedidoService.getPedidosByEstado("PENDIENTE");
    }

    /**
     * Endpoint para que CAJA vea pedidos PREPARADOS.
     * (Para saber que ya puede cobrar).
     */
    @GetMapping("/preparados")
    @PreAuthorize("hasRole('CAJA')")
    public List<Pedido> getPedidosPreparados() {
        return pedidoService.getPedidosByEstado("PREPARADO");
    }

    /**
     * Endpoint para que CAJA vea su "lista de trabajo" activa.
     * (Tanto pendientes como preparados).
     */
    @GetMapping("/activos")
    @PreAuthorize("hasRole('CAJA')")
    public List<Pedido> getPedidosActivosCaja() {
        List<String> estados = List.of("PENDIENTE", "PREPARADO");
        return pedidoService.getPedidosByEstados(estados);
    }
    /**
     * Endpoint para que COCINA marque un pedido como PREPARADO.
     * Usamos PUT para actualizar el estado.
     */
    @PutMapping("/{id}/preparar")
    @PreAuthorize("hasRole('COCINA')")
    public ResponseEntity<?> marcarPedidoPreparado(@PathVariable("id") Integer idPedido) {
        try {
            Pedido pedidoActualizado = pedidoService.marcarComoPreparado(idPedido);
            return ResponseEntity.ok(pedidoActualizado);

        } catch (PedidoException e) {
            // Si el pedido no se encuentra o el estado es incorrecto
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error interno: " + e.getMessage());
        }
    }
    /**
     * Endpoint para que CAJA registre el PAGO de un pedido.
     */
    @PostMapping("/{id}/pagar")
    @PreAuthorize("hasRole('CAJA')")
    public ResponseEntity<?> registrarPagoPedido(
            @PathVariable("id") Integer idPedido,
            @RequestBody PagoRequestDTO pagoRequest) {

        try {
            // 1. Cambiamos el tipo de 'Pedido' a 'ComprobanteDTO'
            ComprobanteDTO comprobante = pedidoService.registrarPago(idPedido, pagoRequest); // <-- LÍNEA CORREGIDA

            // 2. Devolvemos el comprobante
            return ResponseEntity.ok(comprobante); // <-- LÍNEA CORREGIDA

        } catch (PedidoException e) {
            // Si el pedido no está 'PREPARADO' o no se encuentra
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error interno: " + e.getMessage());
        }
    }
}
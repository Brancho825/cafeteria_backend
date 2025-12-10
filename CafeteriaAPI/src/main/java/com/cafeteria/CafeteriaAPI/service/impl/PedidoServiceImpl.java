package com.cafeteria.CafeteriaAPI.service.impl;

import com.cafeteria.CafeteriaAPI.config.CafeteriaConfig;
import com.cafeteria.CafeteriaAPI.dto.ComprobanteDTO;
import com.cafeteria.CafeteriaAPI.dto.ItemPedidoDTO;
import com.cafeteria.CafeteriaAPI.dto.PagoRequestDTO;
import com.cafeteria.CafeteriaAPI.dto.PedidoRequestDTO;
import com.cafeteria.CafeteriaAPI.exception.PedidoException;
import com.cafeteria.CafeteriaAPI.exception.ProductoException;
import com.cafeteria.CafeteriaAPI.exception.TurnoException;
import com.cafeteria.CafeteriaAPI.model.*;
import com.cafeteria.CafeteriaAPI.repository.*;
import com.cafeteria.CafeteriaAPI.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap; // <-- NUEVO IMPORT
import java.util.List;
import java.util.Map; // <-- NUEVO IMPORT

@Service
public class PedidoServiceImpl implements PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;
    @Autowired
    private ProductoRepository productoRepository;
    @Autowired
    private TurnoRepository turnoRepository;
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CafeteriaConfig cafeteriaConfig;

    @Override
    @Transactional
    public Pedido crearPedido(PedidoRequestDTO request, String usernameCajero) {

        // 1. Encontrar al cajero y su turno abierto
        // 1. Encontrar el turno adecuado
        Turno turnoAbierto;

        if ("Kiosco".equalsIgnoreCase(usernameCajero)) {
            // Para Kiosco, buscamos CUALQUIER turno abierto
            // (Asumimos que si la tienda está abierta, alguien tiene turno)
            List<Turno> turnosAbiertos = turnoRepository.findByEstado("ABIERTO");
            if (turnosAbiertos.isEmpty()) {
                throw new TurnoException("El sistema está cerrado. No hay turnos abiertos.");
            }
            turnoAbierto = turnosAbiertos.get(0); // Asignamos al primero que encontremos
        } else {
            // Para Cajeros normales, buscamos SU turno específico
            Usuario cajero = usuarioRepository.findByUsername(usernameCajero)
                    .orElseThrow(() -> new TurnoException("Usuario cajero (" + usernameCajero + ") no encontrado."));

            turnoAbierto = turnoRepository.findFirstByCajeroIdUsuarioAndEstado(cajero.getIdUsuario(), "ABIERTO")
                    .orElseThrow(() -> new TurnoException("No tienes un turno abierto. Por favor abre caja primero."));
        }

        // 2. Crear el objeto Pedido principal
        Pedido pedido = new Pedido();
        pedido.setTurno(turnoAbierto);
        pedido.setNombreCliente(request.getNombreCliente());
        pedido.setFechaCreacion(LocalDateTime.now());
        pedido.setEstado("PENDIENTE");
        pedido.setMetodoPago(request.getMetodoPago());

        // 3. Procesar los items del pedido y calcular el total
        BigDecimal totalPedido = BigDecimal.ZERO;
        List<PedidosDetalle> detalles = new ArrayList<>();

        for (ItemPedidoDTO itemDTO : request.getItems()) {
            // Buscar el producto en la DB
            Producto producto = productoRepository.findById(itemDTO.getIdProducto())
                    .orElseThrow(
                            () -> new ProductoException("Producto no encontrado con ID: " + itemDTO.getIdProducto()));

            // Validar disponibilidad
            if (!producto.isDisponible()) {
                throw new ProductoException("El producto '" + producto.getNombre() + "' no está disponible.");
            }

            // Calcular subtotal
            BigDecimal precioUnitario = producto.getPrecio();
            BigDecimal cantidad = new BigDecimal(itemDTO.getCantidad());
            BigDecimal subtotal = precioUnitario.multiply(cantidad);

            // Sumar al total general
            totalPedido = totalPedido.add(subtotal);

            // Crear el objeto de detalle
            PedidosDetalle detalle = new PedidosDetalle();
            detalle.setProducto(producto);
            detalle.setCantidad(itemDTO.getCantidad());
            detalle.setPrecioUnitario(precioUnitario);
            detalle.setSubtotal(subtotal);
            detalle.setObservaciones(itemDTO.getObservaciones()); // <-- Guardo observaciones
            detalle.setPedido(pedido);

            detalles.add(detalle);
        }

        // 4. Asignar el total y la lista de detalles al pedido
        pedido.setTotal(totalPedido);
        pedido.setDetalles(detalles);

        // 5. Guardar el Pedido.
        return pedidoRepository.save(pedido);
    }

    @Override
    public List<Pedido> getPedidosByEstado(String estado) {
        return pedidoRepository.findByEstado(estado);
    }

    @Override
    public List<Pedido> getPedidosByEstados(List<String> estados) {
        return pedidoRepository.findByEstadoIn(estados);
    }

    @Override
    public Pedido marcarComoPreparado(Integer idPedido) {
        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new PedidoException("Pedido no encontrado con ID: " + idPedido));

        if (!"PENDIENTE".equals(pedido.getEstado())) {
            throw new PedidoException("Solo los pedidos en estado 'PENDIENTE' pueden marcarse como preparados.");
        }

        pedido.setEstado("PREPARADO");
        return pedidoRepository.save(pedido);
    }

    @Override
    @Transactional
    public ComprobanteDTO registrarPago(Integer idPedido, PagoRequestDTO pagoRequest) {
        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new PedidoException("Pedido no encontrado con ID: " + idPedido));

        if (!"PREPARADO".equals(pedido.getEstado()) && !"PENDIENTE".equals(pedido.getEstado())) {
            throw new PedidoException("El pedido no está en un estado válido para ser pagado (PENDIENTE o PREPARADO).");
        }

        // Crear el pago
        Pago nuevoPago = new Pago();
        nuevoPago.setMetodoPago(pagoRequest.getMetodoPago());
        nuevoPago.setMonto(pedido.getTotal());
        nuevoPago.setFechaPago(LocalDateTime.now());
        nuevoPago.setPedido(pedido);

        // Actualizar el pedido
        pedido.setPago(nuevoPago);
        pedido.setEstado("PAGADO");

        Pedido pedidoPagado = pedidoRepository.save(pedido);

        // Guardar datos de facturación si vienen en el request
        if (pagoRequest.getTipoComprobante() != null) {
            pedido.setTipoComprobante(pagoRequest.getTipoComprobante());
            pedido.setRuc(pagoRequest.getRuc());
            pedido.setRazonSocial(pagoRequest.getRazonSocial());
            pedidoRepository.save(pedido); // Actualizar con datos de facturación
        }

        // --- CORRECCIÓN AQUÍ ---
        // En lugar de enviar el objeto 'cafeteriaConfig' (que es un Proxy de Spring y
        // falla al serializar),
        // extraemos los datos a un Mapa simple.
        Map<String, String> info = new HashMap<>();
        info.put("nombre", cafeteriaConfig.getNombre());
        info.put("ruc", cafeteriaConfig.getRuc());
        info.put("ubicacion", cafeteriaConfig.getUbicacion());

        return new ComprobanteDTO(info, pedidoPagado);
    }
}
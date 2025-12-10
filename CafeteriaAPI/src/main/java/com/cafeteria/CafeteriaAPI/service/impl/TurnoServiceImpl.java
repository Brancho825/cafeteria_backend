package com.cafeteria.CafeteriaAPI.service.impl;

import com.cafeteria.CafeteriaAPI.dto.ReporteTurnoDTO;
import com.cafeteria.CafeteriaAPI.exception.TurnoException;
import com.cafeteria.CafeteriaAPI.model.Pedido;
import com.cafeteria.CafeteriaAPI.model.Turno;
import com.cafeteria.CafeteriaAPI.model.Usuario;
import com.cafeteria.CafeteriaAPI.repository.TurnoRepository;
import com.cafeteria.CafeteriaAPI.repository.UsuarioRepository;
import com.cafeteria.CafeteriaAPI.service.TurnoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class TurnoServiceImpl implements TurnoService {

    @Autowired
    private TurnoRepository turnoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private static final String ESTADO_ABIERTO = "ABIERTO";
    private static final String ESTADO_CERRADO = "CERRADO";

    @Override
    public Turno abrirTurno(Integer idCajero) {
        Usuario cajero = usuarioRepository.findById(idCajero)
                .orElseThrow(() -> new TurnoException("Usuario cajero no encontrado con ID: " + idCajero));

        turnoRepository.findFirstByCajeroIdUsuarioAndEstado(idCajero, ESTADO_ABIERTO)
                .ifPresent(turno -> {
                    throw new TurnoException("El cajero ya tiene un turno abierto (ID: " + turno.getIdTurno() + ")");
                });

        Turno nuevoTurno = new Turno();
        nuevoTurno.setCajero(cajero);
        nuevoTurno.setFechaApertura(LocalDateTime.now());
        nuevoTurno.setEstado(ESTADO_ABIERTO);

        return turnoRepository.save(nuevoTurno);
    }

    @Override
    public Turno cerrarTurno(Integer idTurno) {
        Turno turno = turnoRepository.findById(idTurno)
                .orElseThrow(() -> new TurnoException("Turno no encontrado con ID: " + idTurno));

        if (ESTADO_CERRADO.equals(turno.getEstado())) {
            throw new TurnoException("El turno (ID: " + idTurno + ") ya se encuentra cerrado.");
        }

        turno.setFechaCierre(LocalDateTime.now());
        turno.setEstado(ESTADO_CERRADO);

        return turnoRepository.save(turno);
    }

    @Override
    public Optional<Turno> getTurnoActivo(String usernameCajero) {
        Usuario cajero = usuarioRepository.findByUsername(usernameCajero)
                .orElseThrow(() -> new TurnoException("Usuario cajero no encontrado."));
        return turnoRepository.findFirstByCajeroIdUsuarioAndEstado(cajero.getIdUsuario(), ESTADO_ABIERTO);
    }

    @Override
    public ReporteTurnoDTO getReporteTurno(Integer idTurno) {
        Turno turno = turnoRepository.findById(idTurno)
                .orElseThrow(() -> new TurnoException("Turno no encontrado con ID: " + idTurno));

        BigDecimal ventasTotales = BigDecimal.ZERO;
        Map<String, BigDecimal> desglose = new HashMap<>();

        // Filtrar solo pagados
        List<Pedido> pedidosPagados = turno.getPedidos().stream()
                .filter(pedido -> "PAGADO".equals(pedido.getEstado()))
                .toList();

        for (Pedido pedido : pedidosPagados) {
            BigDecimal totalPedido = pedido.getTotal();
            String metodoPago = pedido.getPago().getMetodoPago();

            ventasTotales = ventasTotales.add(totalPedido);
            desglose.put(
                    metodoPago,
                    desglose.getOrDefault(metodoPago, BigDecimal.ZERO).add(totalPedido)
            );
        }

        ReporteTurnoDTO reporte = new ReporteTurnoDTO();
        reporte.setTurnoInfo(turno);
        reporte.setTotalPedidos(pedidosPagados.size());
        reporte.setVentasTotales(ventasTotales);
        reporte.setDesgloseMetodoPago(desglose);

        // --- ¡AQUÍ AÑADIMOS LA LISTA PARA EL PDF DETALLADO! ---
        reporte.setListaVentas(pedidosPagados);

        return reporte;
    }
    @Override
    public List<Turno> obtenerTodosTurnosActivos() {
        return turnoRepository.findByEstado("ABIERTO");
    }
}
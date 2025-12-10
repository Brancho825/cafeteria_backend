package com.cafeteria.CafeteriaAPI.service.impl;

import com.cafeteria.CafeteriaAPI.dto.ReporteGeneralDTO;
import com.cafeteria.CafeteriaAPI.model.Pedido;
import com.cafeteria.CafeteriaAPI.repository.PedidoRepository;
import com.cafeteria.CafeteriaAPI.service.ReporteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReporteServiceImpl implements ReporteService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Override
    public ReporteGeneralDTO getReporteVentas(LocalDate fechaInicio, LocalDate fechaFin) {

        LocalDateTime inicio = fechaInicio.atStartOfDay();
        LocalDateTime fin = fechaFin.atTime(LocalTime.MAX);

        // 1. Buscamos TODOS los pedidos en ese rango
        List<Pedido> todosLosPedidos = pedidoRepository.findAllByFechaCreacionBetween(inicio, fin);

        // 2. Filtramos solo los que están PAGADOS
        List<Pedido> pedidosPagados = todosLosPedidos.stream()
                .filter(p -> "PAGADO".equals(p.getEstado()))
                .collect(Collectors.toList());

        // 3. Calculamos el total
        BigDecimal ventasTotales = BigDecimal.ZERO;
        for (Pedido p : pedidosPagados) {
            ventasTotales = ventasTotales.add(p.getTotal());
        }

        // 4. Construimos el reporte
        ReporteGeneralDTO reporte = new ReporteGeneralDTO();
        reporte.setFechaInicio(inicio);
        reporte.setFechaFin(fin);
        reporte.setTotalPedidosPagados(pedidosPagados.size());
        reporte.setVentasTotales(ventasTotales);

        // ¡IMPORTANTE! Enviamos la lista para que el PDF la use
        reporte.setListaVentas(pedidosPagados);

        return reporte;
    }
}
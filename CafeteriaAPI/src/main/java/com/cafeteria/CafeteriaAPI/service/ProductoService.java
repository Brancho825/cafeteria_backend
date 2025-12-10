package com.cafeteria.CafeteriaAPI.service;

import com.cafeteria.CafeteriaAPI.model.Producto;
import java.util.List;
import java.util.Optional;

public interface ProductoService {
    List<Producto> getAllProductos();
    List<Producto> getProductosDisponibles(); // Para la CAJA
    Optional<Producto> getProductoById(Integer id);
    Producto saveProducto(Producto producto);
    void deleteProducto(Integer id);
}
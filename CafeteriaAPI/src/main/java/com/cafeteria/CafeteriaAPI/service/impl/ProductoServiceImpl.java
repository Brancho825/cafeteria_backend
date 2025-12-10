package com.cafeteria.CafeteriaAPI.service.impl;

import com.cafeteria.CafeteriaAPI.model.Producto;
import com.cafeteria.CafeteriaAPI.repository.ProductoRepository;
import com.cafeteria.CafeteriaAPI.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service // Le dice a Spring que esta es una clase de Servicio
public class ProductoServiceImpl implements ProductoService {

    @Autowired // Inyecta el repositorio para acceder a la DB
    private ProductoRepository productoRepository;

    @Override
    public List<Producto> getAllProductos() {
        return productoRepository.findAll();
    }

    @Override
    public List<Producto> getProductosDisponibles() {
        // Usamos el método que creamos en el repositorio
        return productoRepository.findByDisponible(true);
    }

    @Override
    public Optional<Producto> getProductoById(Integer id) {
        return productoRepository.findById(id);
    }

    @Override
    public Producto saveProducto(Producto producto) {
        return productoRepository.save(producto);
    }

    @Override
    public void deleteProducto(Integer id) {
        productoRepository.deleteById(id);
    }
}
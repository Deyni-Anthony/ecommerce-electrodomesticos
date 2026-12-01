package com.electrodomesticos.ecommerce.service;

import com.electrodomesticos.ecommerce.dto.ProductoRequest;
import com.electrodomesticos.ecommerce.dto.ProductoResponse;
import com.electrodomesticos.ecommerce.entity.Producto;
import com.electrodomesticos.ecommerce.exception.RecursoNoEncontradoException;
import com.electrodomesticos.ecommerce.repository.DetallePedidoRepository;
import com.electrodomesticos.ecommerce.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final DetallePedidoRepository detallePedidoRepository;

    public ProductoService(ProductoRepository productoRepository, DetallePedidoRepository detallePedidoRepository) {
        this.productoRepository = productoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
    }

    public List<ProductoResponse> listar(String nombre) {
        List<Producto> productos;
        if (nombre != null && !nombre.isBlank()) {
            productos = productoRepository.findByNombreContainingIgnoreCase(nombre);
        } else {
            productos = productoRepository.findAll();
        }
        return productos.stream().map(ProductoResponse::desde).toList();
    }

    public List<ProductoResponse> listarDisponibles() {
        return productoRepository.listarDisponibles().stream()
                .map(ProductoResponse::desde)
                .toList();
    }

    public ProductoResponse obtener(Long id) {
        return ProductoResponse.desde(buscarPorId(id));
    }

    public ProductoResponse crear(ProductoRequest request) {
        validar(request);

        Producto producto = new Producto(
                request.getNombre(),
                request.getDescripcion(),
                request.getPrecio(),
                request.getStock()
        );

        return ProductoResponse.desde(productoRepository.save(producto));
    }

    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        validar(request);

        Producto producto = buscarPorId(id);
        producto.setNombre(request.getNombre());
        producto.setDescripcion(request.getDescripcion());
        producto.setPrecio(request.getPrecio());
        producto.setStock(request.getStock());

        return ProductoResponse.desde(productoRepository.save(producto));
    }

    public void eliminar(Long id) {
        Producto producto = buscarPorId(id);

        // Un producto que ya fue comprado no se puede borrar, porque rompe el historial de pedidos
        if (detallePedidoRepository.existsByProductoId(id)) {
            throw new IllegalStateException("No se puede eliminar un producto que ya forma parte de pedidos");
        }

        productoRepository.delete(producto);
    }

    private Producto buscarPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
    }

    private void validar(ProductoRequest request) {
        if (request.getNombre() == null || request.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio");
        }
        if (request.getPrecio() == null || request.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a 0");
        }
        if (request.getStock() == null || request.getStock() < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
    }
}

package com.electrodomesticos.ecommerce.service;

import com.electrodomesticos.ecommerce.dto.ItemPedidoRequest;
import com.electrodomesticos.ecommerce.dto.PedidoRequest;
import com.electrodomesticos.ecommerce.dto.PedidoResponse;
import com.electrodomesticos.ecommerce.entity.Cliente;
import com.electrodomesticos.ecommerce.entity.DetallePedido;
import com.electrodomesticos.ecommerce.entity.EstadoPedido;
import com.electrodomesticos.ecommerce.entity.Pedido;
import com.electrodomesticos.ecommerce.entity.Producto;
import com.electrodomesticos.ecommerce.exception.RecursoNoEncontradoException;
import com.electrodomesticos.ecommerce.repository.ClienteRepository;
import com.electrodomesticos.ecommerce.repository.PedidoRepository;
import com.electrodomesticos.ecommerce.repository.ProductoRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// @Transactional: todo el metodo se ejecuta en una sola transaccion de base de datos.
// Si algo falla (por ejemplo, stock insuficiente), no se guarda nada a medias.
@Service
@Transactional
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProductoRepository productoRepository;

    public PedidoService(PedidoRepository pedidoRepository, ClienteRepository clienteRepository,
                         ProductoRepository productoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.productoRepository = productoRepository;
    }

    public PedidoResponse crear(String correoCliente, PedidoRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("El pedido debe incluir al menos un producto");
        }

        Cliente cliente = clienteRepository.findByCorreoIgnoreCase(correoCliente)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstado(EstadoPedido.PENDIENTE);

        BigDecimal total = BigDecimal.ZERO;

        for (ItemPedidoRequest item : request.getItems()) {
            if (item.getProductoId() == null || item.getCantidad() == null || item.getCantidad() <= 0) {
                throw new IllegalArgumentException("Cada producto debe tener un id y una cantidad mayor a 0");
            }

            Producto producto = productoRepository.findById(item.getProductoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + item.getProductoId()));

            // Se descuenta el stock; si no alcanza, se rechaza el pedido completo
            if (producto.getStock() < item.getCantidad()) {
                throw new IllegalStateException("Stock insuficiente para: " + producto.getNombre());
            }
            producto.setStock(producto.getStock() - item.getCantidad());

            // El precio se copia en el detalle para que no cambie si luego se edita el producto
            DetallePedido detalle = new DetallePedido(producto, item.getCantidad(), producto.getPrecio());
            pedido.agregarDetalle(detalle);

            total = total.add(detalle.calcularSubtotal());
        }

        pedido.setTotal(total);

        return PedidoResponse.desde(pedidoRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarMisPedidos(String correoCliente) {
        Cliente cliente = clienteRepository.findByCorreoIgnoreCase(correoCliente)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));

        return pedidoRepository.findByClienteIdOrderByFechaDesc(cliente.getId()).stream()
                .map(PedidoResponse::desde)
                .toList();
    }

    public PedidoResponse cancelar(Long idPedido, String correoCliente) {
        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido no encontrado"));

        // Un cliente solo puede cancelar sus propios pedidos
        if (!pedido.getCliente().getCorreo().equalsIgnoreCase(correoCliente)) {
            throw new AccessDeniedException("Solo puedes cancelar tus propios pedidos");
        }

        if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
            throw new IllegalStateException("Solo se pueden cancelar pedidos pendientes");
        }

        // Al cancelar, el stock vuelve a quedar disponible
        for (DetallePedido detalle : pedido.getDetalles()) {
            Producto producto = detalle.getProducto();
            producto.setStock(producto.getStock() + detalle.getCantidad());
        }

        pedido.setEstado(EstadoPedido.CANCELADO);

        return PedidoResponse.desde(pedidoRepository.save(pedido));
    }

    // Para el administrador: todos los pedidos, o solo los de un estado
    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodos(EstadoPedido estado) {
        List<Pedido> pedidos;
        if (estado != null) {
            pedidos = pedidoRepository.buscarPorEstado(estado);
        } else {
            pedidos = pedidoRepository.findAllByOrderByFechaDesc();
        }
        return pedidos.stream().map(PedidoResponse::desde).toList();
    }
}

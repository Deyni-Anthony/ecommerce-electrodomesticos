package com.electrodomesticos.ecommerce.service;

import com.electrodomesticos.ecommerce.dto.ProductoResponse;
import com.electrodomesticos.ecommerce.dto.ProductoVendidoResponse;
import com.electrodomesticos.ecommerce.dto.ResumenReporteResponse;
import com.electrodomesticos.ecommerce.entity.EstadoPedido;
import com.electrodomesticos.ecommerce.repository.ClienteRepository;
import com.electrodomesticos.ecommerce.repository.DetallePedidoRepository;
import com.electrodomesticos.ecommerce.repository.PedidoRepository;
import com.electrodomesticos.ecommerce.repository.ProductoRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

// Reportes basicos del panel administrativo. Solo leen datos, por eso la transaccion es de solo lectura.
@Service
@Transactional(readOnly = true)
public class ReporteService {

    private static final int CANTIDAD_MAS_VENDIDOS = 5;

    private final ClienteRepository clienteRepository;
    private final ProductoRepository productoRepository;
    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;

    public ReporteService(ClienteRepository clienteRepository, ProductoRepository productoRepository,
                          PedidoRepository pedidoRepository, DetallePedidoRepository detallePedidoRepository) {
        this.clienteRepository = clienteRepository;
        this.productoRepository = productoRepository;
        this.pedidoRepository = pedidoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
    }

    public ResumenReporteResponse resumen() {
        long activos = clienteRepository.countByActivo(true);
        long desactivados = clienteRepository.countByActivo(false);

        // El monto vendido es la suma de los pedidos que no estan cancelados
        BigDecimal monto = pedidoRepository.sumarTotalExcepto(EstadoPedido.CANCELADO);

        return new ResumenReporteResponse(
                activos + desactivados,
                activos,
                desactivados,
                productoRepository.count(),
                pedidoRepository.countByEstado(EstadoPedido.PENDIENTE),
                pedidoRepository.countByEstado(EstadoPedido.CANCELADO),
                monto != null ? monto : BigDecimal.ZERO
        );
    }

    public List<ProductoVendidoResponse> productosMasVendidos() {
        return detallePedidoRepository.masVendidos(EstadoPedido.CANCELADO, PageRequest.of(0, CANTIDAD_MAS_VENDIDOS));
    }

    public List<ProductoResponse> productosConStockBajo(int limite) {
        if (limite < 0) {
            throw new IllegalArgumentException("El limite de stock no puede ser negativo");
        }
        return productoRepository.buscarStockBajo(limite).stream()
                .map(ProductoResponse::desde)
                .toList();
    }
}

package com.electrodomesticos.ecommerce.dto;

import com.electrodomesticos.ecommerce.entity.EstadoPedido;
import com.electrodomesticos.ecommerce.entity.Pedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(Long id, Long clienteId, String clienteNombre, LocalDateTime fecha,
                             EstadoPedido estado, BigDecimal total, List<DetallePedidoResponse> detalles) {

    public static PedidoResponse desde(Pedido pedido) {
        return new PedidoResponse(
                pedido.getId(),
                pedido.getCliente().getId(),
                pedido.getCliente().getNombre(),
                pedido.getFecha(),
                pedido.getEstado(),
                pedido.getTotal(),
                pedido.getDetalles().stream().map(DetallePedidoResponse::desde).toList()
        );
    }
}

package com.electrodomesticos.ecommerce.dto;

import com.electrodomesticos.ecommerce.entity.DetallePedido;

import java.math.BigDecimal;

public record DetallePedidoResponse(Long productoId, String productoNombre, Integer cantidad,
                                    BigDecimal precioUnitario, BigDecimal subtotal) {

    public static DetallePedidoResponse desde(DetallePedido detalle) {
        return new DetallePedidoResponse(
                detalle.getProducto().getId(),
                detalle.getProducto().getNombre(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                detalle.calcularSubtotal()
        );
    }
}

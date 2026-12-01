package com.electrodomesticos.ecommerce.dto;

import java.math.BigDecimal;

public record ResumenReporteResponse(long totalClientes, long clientesActivos, long clientesDesactivados,
                                     long totalProductos, long pedidosPendientes, long pedidosCancelados,
                                     BigDecimal montoVendido) {
}

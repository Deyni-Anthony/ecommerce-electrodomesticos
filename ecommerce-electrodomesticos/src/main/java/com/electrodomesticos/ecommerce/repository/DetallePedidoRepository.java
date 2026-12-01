package com.electrodomesticos.ecommerce.repository;

import com.electrodomesticos.ecommerce.dto.ProductoVendidoResponse;
import com.electrodomesticos.ecommerce.entity.DetallePedido;
import com.electrodomesticos.ecommerce.entity.EstadoPedido;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {

    // Sirve para saber si un producto ya fue comprado en algun pedido
    boolean existsByProductoId(Long productoId);

    // Consulta JPQL con GROUP BY: unidades vendidas por producto, de mayor a menor,
    // sin contar los pedidos del estado indicado (por ejemplo, los cancelados)
    @Query("SELECT new com.electrodomesticos.ecommerce.dto.ProductoVendidoResponse(d.producto.id, d.producto.nombre, SUM(d.cantidad)) "
            + "FROM DetallePedido d WHERE d.pedido.estado <> :estado "
            + "GROUP BY d.producto.id, d.producto.nombre ORDER BY SUM(d.cantidad) DESC")
    List<ProductoVendidoResponse> masVendidos(@Param("estado") EstadoPedido estado, Pageable pageable);
}

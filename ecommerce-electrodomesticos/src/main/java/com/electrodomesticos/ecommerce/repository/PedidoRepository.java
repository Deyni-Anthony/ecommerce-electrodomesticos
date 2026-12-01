package com.electrodomesticos.ecommerce.repository;

import com.electrodomesticos.ecommerce.entity.EstadoPedido;
import com.electrodomesticos.ecommerce.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    // Historial de un cliente, del mas reciente al mas antiguo
    List<Pedido> findByClienteIdOrderByFechaDesc(Long clienteId);

    List<Pedido> findAllByOrderByFechaDesc();

    // Consulta JPQL: pedidos filtrados por estado
    @Query("SELECT p FROM Pedido p WHERE p.estado = :estado ORDER BY p.fecha DESC")
    List<Pedido> buscarPorEstado(@Param("estado") EstadoPedido estado);

    long countByEstado(EstadoPedido estado);

    // Consulta JPQL: suma el total de los pedidos cuyo estado es distinto al indicado
    @Query("SELECT SUM(p.total) FROM Pedido p WHERE p.estado <> :estado")
    BigDecimal sumarTotalExcepto(@Param("estado") EstadoPedido estado);
}

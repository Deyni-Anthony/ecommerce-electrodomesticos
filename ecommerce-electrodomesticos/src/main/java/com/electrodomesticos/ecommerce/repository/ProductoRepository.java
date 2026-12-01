package com.electrodomesticos.ecommerce.repository;

import com.electrodomesticos.ecommerce.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // Consulta derivada: busca productos cuyo nombre contenga el texto
    List<Producto> findByNombreContainingIgnoreCase(String nombre);

    // Consulta JPQL: solo productos con stock disponible
    @Query("SELECT p FROM Producto p WHERE p.stock > 0 ORDER BY p.nombre")
    List<Producto> listarDisponibles();

    // Consulta JPQL: productos con stock igual o menor al limite, los mas bajos primero
    @Query("SELECT p FROM Producto p WHERE p.stock <= :limite ORDER BY p.stock ASC, p.nombre")
    List<Producto> buscarStockBajo(@Param("limite") int limite);
}

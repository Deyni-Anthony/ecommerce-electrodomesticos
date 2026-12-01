package com.electrodomesticos.ecommerce.repository;

import com.electrodomesticos.ecommerce.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    // Consultas derivadas: Spring las arma a partir del nombre del metodo
    Optional<Cliente> findByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCase(String correo);

    // Cuenta los clientes activos o desactivados (para el reporte)
    long countByActivo(boolean activo);
}

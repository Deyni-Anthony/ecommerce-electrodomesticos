package com.electrodomesticos.ecommerce.repository;

import com.electrodomesticos.ecommerce.entity.Administrador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdministradorRepository extends JpaRepository<Administrador, Long> {

    Optional<Administrador> findByCorreoIgnoreCase(String correo);
}

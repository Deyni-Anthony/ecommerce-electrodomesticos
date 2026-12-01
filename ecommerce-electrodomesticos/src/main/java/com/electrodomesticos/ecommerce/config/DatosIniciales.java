package com.electrodomesticos.ecommerce.config;

import com.electrodomesticos.ecommerce.entity.Administrador;
import com.electrodomesticos.ecommerce.entity.Cliente;
import com.electrodomesticos.ecommerce.entity.Producto;
import com.electrodomesticos.ecommerce.repository.AdministradorRepository;
import com.electrodomesticos.ecommerce.repository.ClienteRepository;
import com.electrodomesticos.ecommerce.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

// Carga datos de prueba al iniciar la aplicacion, solo si las tablas estan vacias
// (ahora los datos se guardan en MySQL y no se pierden al reiniciar).
@Component
public class DatosIniciales implements CommandLineRunner {

    private final AdministradorRepository administradorRepository;
    private final ClienteRepository clienteRepository;
    private final ProductoRepository productoRepository;
    private final PasswordEncoder passwordEncoder;

    public DatosIniciales(AdministradorRepository administradorRepository, ClienteRepository clienteRepository,
                          ProductoRepository productoRepository, PasswordEncoder passwordEncoder) {
        this.administradorRepository = administradorRepository;
        this.clienteRepository = clienteRepository;
        this.productoRepository = productoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (administradorRepository.count() == 0) {
            administradorRepository.save(new Administrador("Administrador", "admin@correo.com", passwordEncoder.encode("admin1234")));
        }

        if (clienteRepository.count() == 0) {
            clienteRepository.save(new Cliente("Juan Pérez", "juan@correo.com", passwordEncoder.encode("12345678"), "Av. Siempre Viva 123", "999888777"));
            clienteRepository.save(new Cliente("María Gómez", "maria@correo.com", passwordEncoder.encode("87654321"), "Jr. Las Flores 456", "999111222"));
            clienteRepository.save(new Cliente("Carlos Ruiz", "carlos@correo.com", passwordEncoder.encode("11223344"), "Calle Los Pinos 789", "999333444"));
        }

        if (productoRepository.count() == 0) {
            productoRepository.save(new Producto("Refrigeradora No Frost 300L", "Refrigeradora de dos puertas con congelador", new BigDecimal("1899.90"), 10));
            productoRepository.save(new Producto("Lavadora Automática 12 kg", "Lavadora de carga frontal", new BigDecimal("1499.00"), 8));
            productoRepository.save(new Producto("Microondas 20L", "Microondas con grill", new BigDecimal("349.90"), 15));
            productoRepository.save(new Producto("Licuadora 600W", "Licuadora con jarra de vidrio", new BigDecimal("159.90"), 25));
            productoRepository.save(new Producto("Cocina a Gas 4 Hornillas", "Cocina con horno y encendido automático", new BigDecimal("899.00"), 6));
        }
    }
}

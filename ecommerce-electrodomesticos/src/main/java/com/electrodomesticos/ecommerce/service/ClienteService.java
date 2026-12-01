package com.electrodomesticos.ecommerce.service;

import com.electrodomesticos.ecommerce.dto.ClienteResponse;
import com.electrodomesticos.ecommerce.dto.EditarPerfilRequest;
import com.electrodomesticos.ecommerce.dto.RegistroClienteRequest;
import com.electrodomesticos.ecommerce.entity.Cliente;
import com.electrodomesticos.ecommerce.exception.RecursoNoEncontradoException;
import com.electrodomesticos.ecommerce.repository.ClienteRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ClienteService {

    private static final int LONGITUD_MINIMA_PASSWORD = 8;

    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;

    public ClienteService(ClienteRepository clienteRepository, PasswordEncoder passwordEncoder) {
        this.clienteRepository = clienteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public ClienteResponse registrar(RegistroClienteRequest request) {
        if (request.getNombre() == null || request.getNombre().isBlank()
                || request.getCorreo() == null || request.getCorreo().isBlank()) {
            throw new IllegalArgumentException("El nombre y el correo son obligatorios");
        }

        // Regla: el correo debe ser unico
        if (clienteRepository.existsByCorreoIgnoreCase(request.getCorreo())) {
            throw new IllegalArgumentException("Ya existe una cuenta registrada con este correo");
        }

        // Regla: la contraseña debe cumplir un minimo de caracteres
        validarPassword(request.getPassword());

        Cliente cliente = new Cliente(
                request.getNombre(),
                request.getCorreo(),
                passwordEncoder.encode(request.getPassword()),
                request.getDireccion(),
                request.getTelefono()
        );

        return ClienteResponse.desde(clienteRepository.save(cliente));
    }

    public ClienteResponse iniciarSesion(String correo, String password) {
        Cliente cliente = clienteRepository.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new IllegalArgumentException("Correo o contraseña incorrectos"));

        if (password == null || !passwordEncoder.matches(password, cliente.getPassword())) {
            throw new IllegalArgumentException("Correo o contraseña incorrectos");
        }

        // Regla: solo puede iniciar sesion si la cuenta esta activa
        if (!cliente.isActivo()) {
            throw new IllegalStateException("La cuenta se encuentra desactivada");
        }

        return ClienteResponse.desde(cliente);
    }

    public ClienteResponse recuperarPassword(String correo, String nuevaPassword) {
        // Regla: la recuperacion solo puede solicitarse con un correo registrado
        Cliente cliente = clienteRepository.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe una cuenta con este correo"));

        validarPassword(nuevaPassword);

        cliente.setPassword(passwordEncoder.encode(nuevaPassword));
        return ClienteResponse.desde(clienteRepository.save(cliente));
    }

    public ClienteResponse editarPerfil(Long idCliente, String correoAutenticado, EditarPerfilRequest request) {
        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));

        // Regla: el cliente solo puede editar su propia informacion
        if (!cliente.getCorreo().equalsIgnoreCase(correoAutenticado)) {
            throw new AccessDeniedException("Solo puedes editar tu propio perfil");
        }

        if (request.getNombre() == null || request.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        cliente.setNombre(request.getNombre());
        cliente.setDireccion(request.getDireccion());
        cliente.setTelefono(request.getTelefono());

        return ClienteResponse.desde(clienteRepository.save(cliente));
    }

    private void validarPassword(String password) {
        if (password == null || password.length() < LONGITUD_MINIMA_PASSWORD) {
            throw new IllegalArgumentException("La contraseña debe tener al menos " + LONGITUD_MINIMA_PASSWORD + " caracteres");
        }
    }
}

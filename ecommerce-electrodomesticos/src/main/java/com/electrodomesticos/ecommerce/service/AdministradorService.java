package com.electrodomesticos.ecommerce.service;

import com.electrodomesticos.ecommerce.dto.ClienteResponse;
import com.electrodomesticos.ecommerce.entity.Cliente;
import com.electrodomesticos.ecommerce.exception.RecursoNoEncontradoException;
import com.electrodomesticos.ecommerce.repository.ClienteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdministradorService {

    private final ClienteRepository clienteRepository;

    public AdministradorService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    // Regla: solo el administrador puede ver la lista completa de usuarios
    public List<ClienteResponse> listarClientes() {
        return clienteRepository.findAll().stream()
                .map(ClienteResponse::desde)
                .toList();
    }

    // Regla: solo el administrador puede cambiar el estado de una cuenta
    public ClienteResponse cambiarEstadoCliente(Long idCliente, boolean activo) {
        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));

        cliente.setActivo(activo);
        return ClienteResponse.desde(clienteRepository.save(cliente));
    }
}

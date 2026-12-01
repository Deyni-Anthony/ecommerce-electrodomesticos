package com.electrodomesticos.ecommerce.controller;

import com.electrodomesticos.ecommerce.dto.ClienteResponse;
import com.electrodomesticos.ecommerce.dto.EditarPerfilRequest;
import com.electrodomesticos.ecommerce.dto.LoginRequest;
import com.electrodomesticos.ecommerce.dto.RecuperarPasswordRequest;
import com.electrodomesticos.ecommerce.dto.RegistroClienteRequest;
import com.electrodomesticos.ecommerce.service.ClienteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    // Registro de cliente (publico)
    @PostMapping("/registro")
    public ResponseEntity<ClienteResponse> registrar(@RequestBody RegistroClienteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.registrar(request));
    }

    // Verifica las credenciales del cliente (publico)
    @PostMapping("/login")
    public ResponseEntity<ClienteResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(clienteService.iniciarSesion(request.getCorreo(), request.getPassword()));
    }

    // Recuperacion de contraseña (publico)
    @PostMapping("/recuperar-password")
    public ResponseEntity<ClienteResponse> recuperarPassword(@RequestBody RecuperarPasswordRequest request) {
        return ResponseEntity.ok(clienteService.recuperarPassword(request.getCorreo(), request.getNuevaPassword()));
    }

    // Edicion de perfil: solo el propio cliente autenticado
    @PutMapping("/{id}/perfil")
    public ResponseEntity<ClienteResponse> editarPerfil(@PathVariable Long id,
                                                        @RequestBody EditarPerfilRequest request,
                                                        Authentication authentication) {
        return ResponseEntity.ok(clienteService.editarPerfil(id, authentication.getName(), request));
    }
}

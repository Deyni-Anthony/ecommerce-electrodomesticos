package com.electrodomesticos.ecommerce.controller;

import com.electrodomesticos.ecommerce.dto.LoginRequest;
import com.electrodomesticos.ecommerce.dto.LoginResponse;
import com.electrodomesticos.ecommerce.dto.UsuarioActualResponse;
import com.electrodomesticos.ecommerce.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Inicio de sesion para ADMIN y CLIENTE: devuelve el token JWT (publico)
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request.getCorreo(), request.getPassword()));
    }

    // Devuelve el usuario autenticado y su rol, a partir del token
    @GetMapping("/perfil")
    public ResponseEntity<UsuarioActualResponse> perfil(Authentication authentication) {
        return ResponseEntity.ok(authService.obtenerUsuarioActual(authentication.getName()));
    }
}

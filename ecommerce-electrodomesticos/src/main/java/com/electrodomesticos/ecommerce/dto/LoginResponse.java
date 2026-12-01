package com.electrodomesticos.ecommerce.dto;

// Respuesta del inicio de sesión: el token JWT y los datos del usuario
public record LoginResponse(String token, String tipo, long expiraEnSegundos, UsuarioActualResponse usuario) {
}

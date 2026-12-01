package com.electrodomesticos.ecommerce.dto;

public record UsuarioActualResponse(Long id, String nombre, String correo, String rol,
                                    String direccion, String telefono) {
}

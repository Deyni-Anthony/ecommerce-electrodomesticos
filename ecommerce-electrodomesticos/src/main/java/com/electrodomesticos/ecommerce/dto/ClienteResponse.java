package com.electrodomesticos.ecommerce.dto;

import com.electrodomesticos.ecommerce.entity.Cliente;

// Datos del cliente que se devuelven por la API (sin la contraseña)
public record ClienteResponse(Long id, String nombre, String correo, String direccion, String telefono, boolean activo) {

    public static ClienteResponse desde(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNombre(),
                cliente.getCorreo(),
                cliente.getDireccion(),
                cliente.getTelefono(),
                cliente.isActivo()
        );
    }
}

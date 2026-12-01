package com.electrodomesticos.ecommerce.security;

import com.electrodomesticos.ecommerce.repository.AdministradorRepository;
import com.electrodomesticos.ecommerce.repository.ClienteRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// Le dice a Spring Security como buscar a los usuarios: primero entre los administradores y luego entre los clientes
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final AdministradorRepository administradorRepository;
    private final ClienteRepository clienteRepository;

    public CustomUserDetailsService(AdministradorRepository administradorRepository, ClienteRepository clienteRepository) {
        this.administradorRepository = administradorRepository;
        this.clienteRepository = clienteRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        var administrador = administradorRepository.findByCorreoIgnoreCase(correo);
        if (administrador.isPresent()) {
            return User.withUsername(administrador.get().getCorreo())
                    .password(administrador.get().getPassword())
                    .roles("ADMIN")
                    .build();
        }

        var cliente = clienteRepository.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        // Una cuenta desactivada no puede autenticarse
        return User.withUsername(cliente.getCorreo())
                .password(cliente.getPassword())
                .roles("CLIENTE")
                .disabled(!cliente.isActivo())
                .build();
    }
}

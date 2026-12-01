package com.electrodomesticos.ecommerce.service;

import com.electrodomesticos.ecommerce.dto.LoginResponse;
import com.electrodomesticos.ecommerce.dto.UsuarioActualResponse;
import com.electrodomesticos.ecommerce.exception.RecursoNoEncontradoException;
import com.electrodomesticos.ecommerce.repository.AdministradorRepository;
import com.electrodomesticos.ecommerce.repository.ClienteRepository;
import com.electrodomesticos.ecommerce.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private static final String MENSAJE_CREDENCIALES = "Correo o contraseña incorrectos, o la cuenta está desactivada";

    private final AdministradorRepository administradorRepository;
    private final ClienteRepository clienteRepository;
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(AdministradorRepository administradorRepository, ClienteRepository clienteRepository,
                       UserDetailsService userDetailsService, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.administradorRepository = administradorRepository;
        this.clienteRepository = clienteRepository;
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Verifica las credenciales (ADMIN o CLIENTE) y devuelve un token JWT con los datos del usuario
    public LoginResponse login(String correo, String password) {
        if (correo == null || correo.isBlank() || password == null) {
            throw new BadCredentialsException(MENSAJE_CREDENCIALES);
        }

        UserDetails usuario;
        try {
            usuario = userDetailsService.loadUserByUsername(correo);
        } catch (UsernameNotFoundException e) {
            throw new BadCredentialsException(MENSAJE_CREDENCIALES);
        }

        // Regla: solo inicia sesion una cuenta activa con la contraseña correcta
        if (!usuario.isEnabled() || !passwordEncoder.matches(password, usuario.getPassword())) {
            throw new BadCredentialsException(MENSAJE_CREDENCIALES);
        }

        UsuarioActualResponse datos = obtenerUsuarioActual(usuario.getUsername());
        String token = jwtService.generarToken(datos.correo(), datos.rol());

        return new LoginResponse(token, "Bearer", jwtService.getExpiracionSegundos(), datos);
    }

    // Devuelve los datos del usuario autenticado y su rol (sirve para ADMIN y CLIENTE)
    public UsuarioActualResponse obtenerUsuarioActual(String correo) {
        var administrador = administradorRepository.findByCorreoIgnoreCase(correo);
        if (administrador.isPresent()) {
            var a = administrador.get();
            return new UsuarioActualResponse(a.getId(), a.getNombre(), a.getCorreo(), "ADMIN", null, null);
        }

        var cliente = clienteRepository.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        return new UsuarioActualResponse(cliente.getId(), cliente.getNombre(), cliente.getCorreo(), "CLIENTE",
                cliente.getDireccion(), cliente.getTelefono());
    }
}

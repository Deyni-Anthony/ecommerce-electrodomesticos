package com.electrodomesticos.ecommerce.controller;

import com.electrodomesticos.ecommerce.dto.PedidoRequest;
import com.electrodomesticos.ecommerce.dto.PedidoResponse;
import com.electrodomesticos.ecommerce.service.PedidoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Endpoints del cliente autenticado (rol CLIENTE)
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> crear(@RequestBody PedidoRequest request, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.crear(authentication.getName(), request));
    }

    // Historial de pedidos del cliente autenticado
    @GetMapping("/mis-pedidos")
    public ResponseEntity<List<PedidoResponse>> misPedidos(Authentication authentication) {
        return ResponseEntity.ok(pedidoService.listarMisPedidos(authentication.getName()));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<PedidoResponse> cancelar(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(pedidoService.cancelar(id, authentication.getName()));
    }
}

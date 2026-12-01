package com.electrodomesticos.ecommerce.controller;

import com.electrodomesticos.ecommerce.dto.ClienteResponse;
import com.electrodomesticos.ecommerce.dto.PedidoResponse;
import com.electrodomesticos.ecommerce.entity.EstadoPedido;
import com.electrodomesticos.ecommerce.service.AdministradorService;
import com.electrodomesticos.ecommerce.service.PedidoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Todos estos endpoints requieren el rol ADMIN (se configura en SecurityConfig)
@RestController
@RequestMapping("/api/administradores")
public class AdministradorController {

    private final AdministradorService administradorService;
    private final PedidoService pedidoService;

    public AdministradorController(AdministradorService administradorService, PedidoService pedidoService) {
        this.administradorService = administradorService;
        this.pedidoService = pedidoService;
    }

    // Listar clientes registrados
    @GetMapping("/clientes")
    public ResponseEntity<List<ClienteResponse>> listarClientes() {
        return ResponseEntity.ok(administradorService.listarClientes());
    }

    // Activar o desactivar la cuenta de un cliente
    @PatchMapping("/clientes/{id}/estado")
    public ResponseEntity<ClienteResponse> cambiarEstadoCliente(@PathVariable Long id, @RequestParam boolean activo) {
        return ResponseEntity.ok(administradorService.cambiarEstadoCliente(id, activo));
    }

    // Ver los pedidos realizados (opcionalmente filtrados por estado)
    @GetMapping("/pedidos")
    public ResponseEntity<List<PedidoResponse>> listarPedidos(@RequestParam(required = false) EstadoPedido estado) {
        return ResponseEntity.ok(pedidoService.listarTodos(estado));
    }
}

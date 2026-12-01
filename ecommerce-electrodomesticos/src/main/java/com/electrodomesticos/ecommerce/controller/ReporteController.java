package com.electrodomesticos.ecommerce.controller;

import com.electrodomesticos.ecommerce.dto.ProductoResponse;
import com.electrodomesticos.ecommerce.dto.ProductoVendidoResponse;
import com.electrodomesticos.ecommerce.dto.ResumenReporteResponse;
import com.electrodomesticos.ecommerce.service.ReporteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Reportes del panel administrativo. Requieren rol ADMIN (se configura en SecurityConfig).
@RestController
@RequestMapping("/api/administradores/reportes")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping("/resumen")
    public ResponseEntity<ResumenReporteResponse> resumen() {
        return ResponseEntity.ok(reporteService.resumen());
    }

    @GetMapping("/productos-mas-vendidos")
    public ResponseEntity<List<ProductoVendidoResponse>> productosMasVendidos() {
        return ResponseEntity.ok(reporteService.productosMasVendidos());
    }

    // Productos con stock igual o menor al limite (por defecto 5)
    @GetMapping("/stock-bajo")
    public ResponseEntity<List<ProductoResponse>> stockBajo(@RequestParam(defaultValue = "5") int limite) {
        return ResponseEntity.ok(reporteService.productosConStockBajo(limite));
    }
}

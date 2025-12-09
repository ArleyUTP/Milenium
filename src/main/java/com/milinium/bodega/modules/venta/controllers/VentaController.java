package com.milinium.bodega.modules.venta.controllers;

import com.milinium.bodega.modules.venta.dto.CreateVentaRequest;
import com.milinium.bodega.modules.venta.dto.CreateVentaResponse;
import com.milinium.bodega.modules.venta.dto.DetalleVentaResponse;
import com.milinium.bodega.modules.venta.dto.VentaResponse;
import com.milinium.bodega.modules.venta.services.VentaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/ventas")
@RequiredArgsConstructor
public class VentaController {

    private final VentaService ventaService;

    @GetMapping
    public ResponseEntity<List<VentaResponse>> getAll() {
        return ResponseEntity.ok(ventaService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VentaResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(ventaService.findById(id));
    }

    @GetMapping("/{id}/detalles")
    public ResponseEntity<List<DetalleVentaResponse>> getDetallesByVentaId(@PathVariable Integer id) {
        return ResponseEntity.ok(ventaService.findDetallesByVentaId(id));
    }

    @GetMapping("/range")
    public ResponseEntity<List<VentaResponse>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        LocalDateTime inicio = startDate.atStartOfDay();
        LocalDateTime fin = endDate.atTime(LocalTime.MAX);
        return ResponseEntity.ok(ventaService.findByDateRange(inicio, fin));
    }

    @PostMapping
    public ResponseEntity<CreateVentaResponse> create(@Valid @RequestBody CreateVentaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ventaService.create(request));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<VentaResponse> updateEstado(@PathVariable Integer id, @RequestParam String estado) {
        return ResponseEntity.ok(ventaService.updateEstado(id, estado));
    }
}

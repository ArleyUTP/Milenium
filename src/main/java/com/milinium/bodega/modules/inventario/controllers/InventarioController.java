package com.milinium.bodega.modules.inventario.controllers;

import com.milinium.bodega.modules.inventario.dto.InventarioResponse;
import com.milinium.bodega.modules.inventario.dto.UpdateStockRequest;
import com.milinium.bodega.modules.inventario.services.InventarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventario")
@RequiredArgsConstructor
public class InventarioController {

    private final InventarioService inventarioService;

    @GetMapping
    public ResponseEntity<List<InventarioResponse>> getAll() {
        return ResponseEntity.ok(inventarioService.findAll());
    }

    @GetMapping("/producto/{idProducto}")
    public ResponseEntity<InventarioResponse> getByProductoId(@PathVariable Integer idProducto) {
        return ResponseEntity.ok(inventarioService.findByProductoId(idProducto));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<InventarioResponse>> getLowStock() {
        return ResponseEntity.ok(inventarioService.findLowStock());
    }

    @GetMapping("/out-of-stock")
    public ResponseEntity<List<InventarioResponse>> getOutOfStock() {
        return ResponseEntity.ok(inventarioService.findOutOfStock());
    }

    @PutMapping("/{idProducto}")
    public ResponseEntity<InventarioResponse> updateStock(
            @PathVariable Integer idProducto,
            @Valid @RequestBody UpdateStockRequest request) {
        return ResponseEntity.ok(inventarioService.updateStock(idProducto, request));
    }
}

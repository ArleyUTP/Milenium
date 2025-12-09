package com.milinium.bodega.modules.boleta.controllers;

import com.milinium.bodega.modules.boleta.dto.BoletaRequest;
import com.milinium.bodega.modules.boleta.dto.BoletaResponse;
import com.milinium.bodega.modules.boleta.services.BoletaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/boletas")
@RequiredArgsConstructor
public class BoletaController {

    private final BoletaService boletaService;

    @GetMapping
    public ResponseEntity<List<BoletaResponse>> getAll() {
        return ResponseEntity.ok(boletaService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BoletaResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(boletaService.findById(id));
    }

    @GetMapping("/venta/{idVenta}")
    public ResponseEntity<BoletaResponse> getByVentaId(@PathVariable Integer idVenta) {
        return ResponseEntity.ok(boletaService.findByVentaId(idVenta));
    }

    @PostMapping
    public ResponseEntity<BoletaResponse> create(@Valid @RequestBody BoletaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(boletaService.create(request.getIdVenta()));
    }
}

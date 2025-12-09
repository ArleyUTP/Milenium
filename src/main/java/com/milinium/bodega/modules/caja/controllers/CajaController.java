package com.milinium.bodega.modules.caja.controllers;

import com.milinium.bodega.modules.caja.dto.OpenCajaRequest;
import com.milinium.bodega.modules.caja.dto.SesionCajaResponse;
import com.milinium.bodega.modules.caja.services.CajaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/caja")
@RequiredArgsConstructor
public class CajaController {

    private final CajaService cajaService;

    @GetMapping("/current")
    public ResponseEntity<SesionCajaResponse> getCurrentSession() {
        SesionCajaResponse session = cajaService.getCurrentSession();
        if (session == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(session);
    }

    @GetMapping("/sessions")
    public ResponseEntity<List<SesionCajaResponse>> getAllSessions() {
        return ResponseEntity.ok(cajaService.getAllSessions());
    }

    @GetMapping("/sessions/{id}")
    public ResponseEntity<SesionCajaResponse> getSessionById(@PathVariable Integer id) {
        return ResponseEntity.ok(cajaService.findById(id));
    }

    @PostMapping("/open")
    public ResponseEntity<SesionCajaResponse> openSession(@Valid @RequestBody OpenCajaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cajaService.openSession(request.getIdUsuario()));
    }

    @PostMapping("/{idSesion}/close")
    public ResponseEntity<SesionCajaResponse> closeSession(@PathVariable Integer idSesion) {
        return ResponseEntity.ok(cajaService.closeSession(idSesion));
    }
}

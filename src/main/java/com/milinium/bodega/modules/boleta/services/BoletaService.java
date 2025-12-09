package com.milinium.bodega.modules.boleta.services;

import com.milinium.bodega.models.Boleta;
import com.milinium.bodega.models.Venta;
import com.milinium.bodega.modules.boleta.dto.BoletaResponse;
import com.milinium.bodega.modules.cliente.dto.ClienteResponse;
import com.milinium.bodega.modules.venta.dto.VentaResponse;
import com.milinium.bodega.repository.BoletaRepository;
import com.milinium.bodega.repository.VentaRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
public class BoletaService {

    private final BoletaRepository boletaRepository;
    private final VentaRepository ventaRepository;
    private static final AtomicLong counter = new AtomicLong(System.currentTimeMillis() % 100000);

    public List<BoletaResponse> findAll() {
        return boletaRepository.findAllByOrderById().stream()
                .map(this::toResponse)
                .toList();
    }

    public BoletaResponse findById(Integer id) {
        return boletaRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Boleta no encontrada"));
    }

    public BoletaResponse findByVentaId(Integer idVenta) {
        return boletaRepository.findByVentaIdVenta(idVenta)
                .map(this::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Boleta no encontrada para la venta"));
    }

    @Transactional
    public BoletaResponse create(Integer idVenta) {
        Venta venta = ventaRepository.findById(idVenta)
                .orElseThrow(() -> new EntityNotFoundException("Venta no encontrada"));

        if (boletaRepository.findByVentaIdVenta(idVenta).isPresent()) {
            throw new IllegalStateException("Ya existe una boleta para esta venta");
        }

        String numeroBoleta = generateNumeroBoleta();

        Boleta boleta = Boleta.builder()
                .venta(venta)
                .numeroBoleta(numeroBoleta)
                .fechaEmision(LocalDateTime.now())
                .build();

        return toResponse(boletaRepository.save(boleta));
    }

    private String generateNumeroBoleta() {
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long sequence = counter.incrementAndGet();
        return String.format("B%s-%06d", fecha, sequence % 1000000);
    }

    private BoletaResponse toResponse(Boleta boleta) {
        VentaResponse ventaResponse = null;
        if (boleta.getVenta() != null) {
            Venta venta = boleta.getVenta();
            ClienteResponse clienteResponse = null;
            if (venta.getCliente() != null) {
                clienteResponse = ClienteResponse.builder()
                        .idCliente(venta.getCliente().getIdCliente())
                        .nombre(venta.getCliente().getNombre())
                        .telefono(venta.getCliente().getTelefono())
                        .direccion(venta.getCliente().getDireccion())
                        .correo(venta.getCliente().getCorreo())
                        .build();
            }

            ventaResponse = VentaResponse.builder()
                    .idVenta(venta.getIdVenta())
                    .idCliente(venta.getCliente() != null ? venta.getCliente().getIdCliente() : null)
                    .idUsuario(venta.getUsuario() != null ? venta.getUsuario().getIdUsuario() : null)
                    .fechaHora(venta.getFechaHora())
                    .total(venta.getTotal())
                    .metodoPago(venta.getMetodoPago())
                    .estado(venta.getEstado())
                    .cliente(clienteResponse)
                    .build();
        }

        return BoletaResponse.builder()
                .idBoleta(boleta.getIdBoleta())
                .idVenta(boleta.getVenta() != null ? boleta.getVenta().getIdVenta() : null)
                .numeroBoleta(boleta.getNumeroBoleta())
                .fechaEmision(boleta.getFechaEmision())
                .rutaPDF(boleta.getRutaPDF())
                .venta(ventaResponse)
                .build();
    }
}

package com.milinium.bodega.modules.caja.services;

import com.milinium.bodega.models.SesionCaja;
import com.milinium.bodega.models.Usuario;
import com.milinium.bodega.models.Venta;
import com.milinium.bodega.modules.caja.dto.SesionCajaResponse;
import com.milinium.bodega.repository.SesionCajaRepository;
import com.milinium.bodega.repository.UsuarioRepository;
import com.milinium.bodega.repository.VentaRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CajaService {

    private final SesionCajaRepository sesionCajaRepository;
    private final UsuarioRepository usuarioRepository;
    private final VentaRepository ventaRepository;

    public SesionCajaResponse getCurrentSession() {
        return sesionCajaRepository.findFirstByEstadoOrderByIdSesionDesc("Abierta")
                .map(this::toResponseWithRealTimeTotals)
                .orElse(null);
    }

    /**
     * Convierte una sesión a response calculando los totales en tiempo real
     * desde las ventas del día (para sesiones abiertas)
     */
    private SesionCajaResponse toResponseWithRealTimeTotals(SesionCaja sesion) {
        LocalDateTime startOfDay = sesion.getFecha().atStartOfDay();
        LocalDateTime endOfDay = sesion.getFecha().atTime(LocalTime.MAX);

        List<Venta> ventasDelDia = ventaRepository.findByDateRange(startOfDay, endOfDay);

        BigDecimal totalEfectivo = BigDecimal.ZERO;
        BigDecimal totalTarjeta = BigDecimal.ZERO;
        BigDecimal totalYape = BigDecimal.ZERO;

        for (Venta venta : ventasDelDia) {
            if ("Completada".equals(venta.getEstado())) {
                switch (venta.getMetodoPago()) {
                    case "Efectivo" -> totalEfectivo = totalEfectivo.add(venta.getTotal());
                    case "Tarjeta" -> totalTarjeta = totalTarjeta.add(venta.getTotal());
                    case "Yape" -> totalYape = totalYape.add(venta.getTotal());
                }
            }
        }

        return SesionCajaResponse.builder()
                .idSesion(sesion.getIdSesion())
                .fecha(sesion.getFecha())
                .idUsuario(sesion.getUsuario() != null ? sesion.getUsuario().getIdUsuario() : null)
                .totalEfectivo(totalEfectivo)
                .totalTarjeta(totalTarjeta)
                .totalYape(totalYape)
                .totalVentas(totalEfectivo.add(totalTarjeta).add(totalYape))
                .estado(sesion.getEstado())
                .build();
    }

    public List<SesionCajaResponse> getAllSessions() {
        return sesionCajaRepository.findAllByOrderByFechaDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    public SesionCajaResponse findById(Integer id) {
        return sesionCajaRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Sesión de caja no encontrada"));
    }

    @Transactional
    public SesionCajaResponse openSession(Integer idUsuario) {
        if (sesionCajaRepository.findFirstByEstadoOrderByIdSesionDesc("Abierta").isPresent()) {
            throw new IllegalStateException("Ya existe una sesión de caja abierta");
        }

        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

        SesionCaja sesion = SesionCaja.builder()
                .fecha(LocalDate.now())
                .usuario(usuario)
                .totalEfectivo(BigDecimal.ZERO)
                .totalTarjeta(BigDecimal.ZERO)
                .totalVentas(BigDecimal.ZERO)
                .estado("Abierta")
                .build();

        return toResponse(sesionCajaRepository.save(sesion));
    }

    @Transactional
    public SesionCajaResponse closeSession(Integer idSesion) {
        SesionCaja sesion = sesionCajaRepository.findById(idSesion)
                .orElseThrow(() -> new EntityNotFoundException("Sesión de caja no encontrada"));

        if ("Cerrada".equals(sesion.getEstado())) {
            throw new IllegalStateException("La sesión ya está cerrada");
        }

        LocalDateTime startOfDay = sesion.getFecha().atStartOfDay();
        LocalDateTime endOfDay = sesion.getFecha().atTime(LocalTime.MAX);

        List<Venta> ventasDelDia = ventaRepository.findByDateRange(startOfDay, endOfDay);

        BigDecimal totalEfectivo = BigDecimal.ZERO;
        BigDecimal totalTarjeta = BigDecimal.ZERO;
        BigDecimal totalYape = BigDecimal.ZERO;

        for (Venta venta : ventasDelDia) {
            if ("Completada".equals(venta.getEstado())) {
                switch (venta.getMetodoPago()) {
                    case "Efectivo" -> totalEfectivo = totalEfectivo.add(venta.getTotal());
                    case "Tarjeta" -> totalTarjeta = totalTarjeta.add(venta.getTotal());
                    case "Yape" -> totalYape = totalYape.add(venta.getTotal());
                }
            }
        }

        sesion.setTotalEfectivo(totalEfectivo);
        sesion.setTotalTarjeta(totalTarjeta);
        sesion.setTotalVentas(totalEfectivo.add(totalTarjeta).add(totalYape));
        sesion.setEstado("Cerrada");

        return toResponse(sesionCajaRepository.save(sesion));
    }

    private SesionCajaResponse toResponse(SesionCaja sesion) {
        // Calcular totalYape de las ventas del día de la sesión
        LocalDateTime startOfDay = sesion.getFecha().atStartOfDay();
        LocalDateTime endOfDay = sesion.getFecha().atTime(LocalTime.MAX);
        
        BigDecimal totalYape = BigDecimal.ZERO;
        List<Venta> ventasDelDia = ventaRepository.findByDateRange(startOfDay, endOfDay);
        for (Venta venta : ventasDelDia) {
            if ("Completada".equals(venta.getEstado()) && "Yape".equals(venta.getMetodoPago())) {
                totalYape = totalYape.add(venta.getTotal());
            }
        }
        
        return SesionCajaResponse.builder()
                .idSesion(sesion.getIdSesion())
                .fecha(sesion.getFecha())
                .idUsuario(sesion.getUsuario() != null ? sesion.getUsuario().getIdUsuario() : null)
                .totalEfectivo(sesion.getTotalEfectivo())
                .totalTarjeta(sesion.getTotalTarjeta())
                .totalYape(totalYape)
                .totalVentas(sesion.getTotalVentas())
                .estado(sesion.getEstado())
                .build();
    }
}

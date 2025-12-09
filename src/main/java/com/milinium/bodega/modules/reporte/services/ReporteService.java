package com.milinium.bodega.modules.reporte.services;

import com.milinium.bodega.models.Venta;
import com.milinium.bodega.modules.reporte.dto.SalesDataResponse;
import com.milinium.bodega.modules.reporte.dto.TopProductResponse;
import com.milinium.bodega.repository.DetalleVentaRepository;
import com.milinium.bodega.repository.VentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final VentaRepository ventaRepository;
    private final DetalleVentaRepository detalleVentaRepository;

    public List<SalesDataResponse> getSalesData(LocalDate startDate, LocalDate endDate) {
        LocalDateTime inicio = startDate.atStartOfDay();
        LocalDateTime fin = endDate.atTime(LocalTime.MAX);

        List<Venta> ventas = ventaRepository.findByDateRange(inicio, fin);

        Map<String, SalesDataAccumulator> salesByDate = new HashMap<>();

        for (Venta venta : ventas) {
            if ("Completada".equals(venta.getEstado())) {
                String dateKey = venta.getFechaHora().toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE);
                salesByDate.computeIfAbsent(dateKey, k -> new SalesDataAccumulator())
                        .add(venta.getTotal());
            }
        }

        List<SalesDataResponse> result = new ArrayList<>();
        LocalDate current = startDate;

        while (!current.isAfter(endDate)) {
            String dateKey = current.format(DateTimeFormatter.ISO_LOCAL_DATE);
            SalesDataAccumulator accumulator = salesByDate.getOrDefault(dateKey, new SalesDataAccumulator());

            result.add(SalesDataResponse.builder()
                    .date(dateKey)
                    .total(accumulator.total)
                    .cantidad(accumulator.count)
                    .build());

            current = current.plusDays(1);
        }

        return result;
    }

    public List<TopProductResponse> getTopProducts(LocalDate startDate, LocalDate endDate) {
        LocalDateTime inicio = startDate.atStartOfDay();
        LocalDateTime fin = endDate.atTime(LocalTime.MAX);

        List<Object[]> results = detalleVentaRepository.findTopProductsByDateRange(inicio, fin);

        return results.stream()
                .limit(10)
                .map(row -> TopProductResponse.builder()
                        .producto((String) row[0])
                        .cantidad(((Number) row[1]).intValue())
                        .total((BigDecimal) row[2])
                        .build())
                .toList();
    }

    private static class SalesDataAccumulator {
        BigDecimal total = BigDecimal.ZERO;
        int count = 0;

        void add(BigDecimal amount) {
            total = total.add(amount);
            count++;
        }
    }
}

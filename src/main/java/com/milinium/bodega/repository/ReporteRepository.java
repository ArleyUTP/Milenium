package com.milinium.bodega.repository;

import com.milinium.bodega.models.Reporte;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ReporteRepository extends JpaRepository<Reporte, Integer> {

    List<Reporte> findByTipo(String tipo);

    List<Reporte> findByFechaGeneracionBetween(LocalDateTime inicio, LocalDateTime fin);

    List<Reporte> findAllByOrderByFechaGeneracionDesc();
}

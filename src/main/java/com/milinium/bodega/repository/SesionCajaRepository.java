package com.milinium.bodega.repository;

import com.milinium.bodega.models.SesionCaja;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SesionCajaRepository extends JpaRepository<SesionCaja, Integer> {

    Optional<SesionCaja> findByFechaAndEstado(LocalDate fecha, String estado);

    Optional<SesionCaja> findFirstByEstadoOrderByIdSesionDesc(String estado);

    List<SesionCaja> findByUsuarioIdUsuario(Integer idUsuario);

    List<SesionCaja> findByFecha(LocalDate fecha);

    List<SesionCaja> findAllByOrderByFechaDesc();
}

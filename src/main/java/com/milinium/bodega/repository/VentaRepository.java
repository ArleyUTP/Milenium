package com.milinium.bodega.repository;

import com.milinium.bodega.models.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, Integer> {

    List<Venta> findByUsuarioIdUsuario(Integer idUsuario);

    List<Venta> findByClienteIdCliente(Integer idCliente);

    List<Venta> findByFechaHoraBetween(LocalDateTime inicio, LocalDateTime fin);

    List<Venta> findByEstado(String estado);

    @Query("SELECT v FROM Venta v WHERE v.fechaHora >= :inicio AND v.fechaHora <= :fin")
    List<Venta> findByDateRange(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("SELECT SUM(v.total) FROM Venta v WHERE v.fechaHora >= :inicio AND v.fechaHora <= :fin AND v.estado = 'Completada'")
    Double sumTotalByDateRange(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    List<Venta> findAllByOrderByFechaHoraDesc();
}

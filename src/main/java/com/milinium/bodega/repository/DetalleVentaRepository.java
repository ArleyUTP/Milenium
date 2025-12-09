package com.milinium.bodega.repository;

import com.milinium.bodega.models.DetalleVenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Integer> {

    List<DetalleVenta> findByVentaIdVenta(Integer idVenta);

    List<DetalleVenta> findByProductoIdProducto(Integer idProducto);

    @Query("SELECT dv.producto.nombre, SUM(dv.cantidad), SUM(dv.subtotal) FROM DetalleVenta dv " +
           "WHERE dv.venta.fechaHora >= :inicio AND dv.venta.fechaHora <= :fin " +
           "GROUP BY dv.producto.idProducto, dv.producto.nombre ORDER BY SUM(dv.cantidad) DESC")
    List<Object[]> findTopProductsByDateRange(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);
}

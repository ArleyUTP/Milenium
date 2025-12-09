package com.milinium.bodega.repository;

import com.milinium.bodega.models.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    Optional<Producto> findByCodigoBarra(String codigoBarra);

    List<Producto> findByCategoria(String categoria);

    @Query("SELECT p FROM Producto p WHERE LOWER(p.nombre) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(p.codigoBarra) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Producto> search(@Param("query") String query);

    List<Producto> findByNombreContainingIgnoreCase(String nombre);
}

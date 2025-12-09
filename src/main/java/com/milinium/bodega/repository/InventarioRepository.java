package com.milinium.bodega.repository;

import com.milinium.bodega.models.Inventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface InventarioRepository extends JpaRepository<Inventario, Integer> {

    Optional<Inventario> findByProductoIdProducto(Integer idProducto);

    @Query("SELECT i FROM Inventario i WHERE i.cantidad <= i.stockMinimo")
    List<Inventario> findLowStock();

    @Query("SELECT i FROM Inventario i WHERE i.cantidad = 0")
    List<Inventario> findOutOfStock();
}

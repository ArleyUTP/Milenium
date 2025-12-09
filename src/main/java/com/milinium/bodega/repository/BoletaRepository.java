package com.milinium.bodega.repository;

import com.milinium.bodega.models.Boleta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BoletaRepository extends JpaRepository<Boleta, Integer> {

    Optional<Boleta> findByVentaIdVenta(Integer idVenta);

    Optional<Boleta> findByNumeroBoleta(String numeroBoleta);
    
    /**
     * Obtiene todas las boletas ordenadas por fecha de emisión de forma descendente
     * (las utlimas boletas emitidas primero).
     */
    @Query("SELECT b FROM Boleta b ORDER BY b.idBoleta DESC")
    List<Boleta> findAllByOrderById();

}

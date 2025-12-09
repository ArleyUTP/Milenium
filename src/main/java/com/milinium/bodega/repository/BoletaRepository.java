package com.milinium.bodega.repository;

import com.milinium.bodega.models.Boleta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BoletaRepository extends JpaRepository<Boleta, Integer> {

    Optional<Boleta> findByVentaIdVenta(Integer idVenta);

    Optional<Boleta> findByNumeroBoleta(String numeroBoleta);
}

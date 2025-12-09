package com.milinium.bodega.modules.caja.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SesionCajaResponse {
    private Integer idSesion;
    private LocalDate fecha;
    private Integer idUsuario;
    private BigDecimal totalEfectivo;
    private BigDecimal totalTarjeta;
    private BigDecimal totalYape;
    private BigDecimal totalVentas;
    private String estado;
}

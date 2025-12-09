package com.milinium.bodega.modules.boleta.dto;

import com.milinium.bodega.modules.venta.dto.VentaResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoletaResponse {
    private Integer idBoleta;
    private Integer idVenta;
    private String numeroBoleta;
    private LocalDateTime fechaEmision;
    private String rutaPDF;
    private VentaResponse venta;
}

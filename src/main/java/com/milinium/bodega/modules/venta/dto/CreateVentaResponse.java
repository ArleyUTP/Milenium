package com.milinium.bodega.modules.venta.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateVentaResponse {
    private VentaResponse venta;
    private List<DetalleVentaResponse> detalles;
}

package com.milinium.bodega.modules.venta.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateVentaRequest {

    @NotNull
    @Valid
    private VentaRequest venta;

    @NotNull
    @Valid
    private List<DetalleVentaRequest> detalles;
}

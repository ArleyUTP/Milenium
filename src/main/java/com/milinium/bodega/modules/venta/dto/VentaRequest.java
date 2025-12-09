package com.milinium.bodega.modules.venta.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VentaRequest {

    @NotNull
    private Integer idCliente;

    @NotNull
    private Integer idUsuario;

    @NotNull
    private BigDecimal total;

    private String metodoPago;

    private String estado;

    @Valid
    private List<DetalleVentaRequest> detalles;
}

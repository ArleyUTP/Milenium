package com.milinium.bodega.modules.inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductoInventarioResponse {
    private Integer idProducto;
    private String nombre;
    private BigDecimal precioUnitario;
    private String categoria;
}

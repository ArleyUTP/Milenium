package com.milinium.bodega.modules.producto.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductoResponse {
    private Integer idProducto;
    private String nombre;
    private String descripcion;
    private BigDecimal precioUnitario;
    private String codigoBarra;
    private String categoria;
    private String unidadMedida;
}

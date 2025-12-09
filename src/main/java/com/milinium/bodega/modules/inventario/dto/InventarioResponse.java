package com.milinium.bodega.modules.inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventarioResponse {
    private Integer idInventario;
    private Integer idProducto;
    private Integer cantidad;
    private Integer stockMinimo;
    private String ubicacion;
    private LocalDateTime fechaActualizacion;
    private ProductoInventarioResponse producto;
}

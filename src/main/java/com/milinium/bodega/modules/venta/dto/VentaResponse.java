package com.milinium.bodega.modules.venta.dto;

import com.milinium.bodega.modules.cliente.dto.ClienteResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VentaResponse {
    private Integer idVenta;
    private Integer idCliente;
    private Integer idUsuario;
    private LocalDateTime fechaHora;
    private BigDecimal total;
    private String metodoPago;
    private String estado;
    private ClienteResponse cliente;
    private List<DetalleVentaResponse> detalles;
}

package com.milinium.bodega.modules.reporte.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesDataResponse {
    private String date;
    private BigDecimal total;
    private Integer cantidad;
}

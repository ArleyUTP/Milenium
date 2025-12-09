package com.milinium.bodega.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "Inventario", indexes = {
    @Index(name = "idx_inventario_producto", columnList = "idProducto"),
    @Index(name = "idx_inventario_cantidad", columnList = "cantidad"),
    @Index(name = "idx_inventario_low_stock", columnList = "cantidad, stockMinimo"),
    @Index(name = "idx_inventario_fecha", columnList = "fechaActualizacion")
})
public class Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer idInventario;

    @OneToOne(optional = false)
    @JoinColumn(name = "idProducto", nullable = false, unique = true)
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;

    private Integer stockMinimo;

    @Column(length = 120)
    private String ubicacion;

    private LocalDateTime fechaActualizacion;
}
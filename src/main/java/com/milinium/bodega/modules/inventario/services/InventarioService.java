package com.milinium.bodega.modules.inventario.services;

import com.milinium.bodega.models.Inventario;
import com.milinium.bodega.models.Producto;
import com.milinium.bodega.modules.inventario.dto.InventarioResponse;
import com.milinium.bodega.modules.inventario.dto.ProductoInventarioResponse;
import com.milinium.bodega.modules.inventario.dto.UpdateStockRequest;
import com.milinium.bodega.repository.InventarioRepository;
import com.milinium.bodega.repository.ProductoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventarioService {

    private final InventarioRepository inventarioRepository;
    private final ProductoRepository productoRepository;

    public List<InventarioResponse> findAll() {
        return inventarioRepository.findAllWithProducto().stream()
                .map(this::toResponse)
                .toList();
    }

    public InventarioResponse findByProductoId(Integer idProducto) {
        return inventarioRepository.findByProductoIdProducto(idProducto)
                .map(this::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Inventario no encontrado"));
    }

    public List<InventarioResponse> findLowStock() {
        return inventarioRepository.findLowStock().stream()
                .map(this::toResponse)
                .toList();
    }

    public List<InventarioResponse> findOutOfStock() {
        return inventarioRepository.findOutOfStock().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public InventarioResponse updateStock(Integer idProducto, UpdateStockRequest request) {
        Inventario inventario = inventarioRepository.findByProductoIdProducto(idProducto)
                .orElseGet(() -> createInventarioForProducto(idProducto));

        if (request.getCantidad() != null) {
            inventario.setCantidad(request.getCantidad());
        }
        if (request.getStockMinimo() != null) {
            inventario.setStockMinimo(request.getStockMinimo());
        }
        if (request.getUbicacion() != null) {
            inventario.setUbicacion(request.getUbicacion());
        }
        inventario.setFechaActualizacion(LocalDateTime.now());

        return toResponse(inventarioRepository.save(inventario));
    }

    @Transactional
    public void decrementStock(Integer idProducto, Integer cantidad) {
        Inventario inventario = inventarioRepository.findByProductoIdProducto(idProducto)
                .orElseThrow(() -> new EntityNotFoundException("Inventario no encontrado para el producto"));

        int newCantidad = inventario.getCantidad() - cantidad;
        if (newCantidad < 0) {
            throw new IllegalStateException("Stock insuficiente");
        }
        inventario.setCantidad(newCantidad);
        inventario.setFechaActualizacion(LocalDateTime.now());
        inventarioRepository.save(inventario);
    }

    private Inventario createInventarioForProducto(Integer idProducto) {
        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado"));

        return Inventario.builder()
                .producto(producto)
                .cantidad(0)
                .stockMinimo(10)
                .fechaActualizacion(LocalDateTime.now())
                .build();
    }

    private InventarioResponse toResponse(Inventario inventario) {
        ProductoInventarioResponse productoResponse = null;
        if (inventario.getProducto() != null) {
            productoResponse = ProductoInventarioResponse.builder()
                    .idProducto(inventario.getProducto().getIdProducto())
                    .nombre(inventario.getProducto().getNombre())
                    .descripcion(inventario.getProducto().getDescripcion())
                    .precioUnitario(inventario.getProducto().getPrecioUnitario())
                    .codigoBarra(inventario.getProducto().getCodigoBarra())
                    .categoria(inventario.getProducto().getCategoria())
                    .unidadMedida(inventario.getProducto().getUnidadMedida())
                    .build();
        }

        return InventarioResponse.builder()
                .idInventario(inventario.getIdInventario())
                .idProducto(inventario.getProducto() != null ? inventario.getProducto().getIdProducto() : null)
                .cantidad(inventario.getCantidad())
                .stockMinimo(inventario.getStockMinimo())
                .ubicacion(inventario.getUbicacion())
                .fechaActualizacion(inventario.getFechaActualizacion())
                .producto(productoResponse)
                .build();
    }
}

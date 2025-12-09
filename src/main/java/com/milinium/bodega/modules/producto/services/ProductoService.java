package com.milinium.bodega.modules.producto.services;

import com.milinium.bodega.models.Producto;
import com.milinium.bodega.modules.producto.dto.ProductoRequest;
import com.milinium.bodega.modules.producto.dto.ProductoResponse;
import com.milinium.bodega.repository.ProductoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;

    public List<ProductoResponse> findAll() {
        return productoRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public ProductoResponse findById(Integer id) {
        return productoRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado"));
    }

    public List<ProductoResponse> search(String query) {
        return productoRepository.search(query).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ProductoResponse> findByCategoria(String categoria) {
        return productoRepository.findByCategoria(categoria).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ProductoResponse create(ProductoRequest request) {
        Producto producto = Producto.builder()
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                .precioUnitario(request.getPrecioUnitario())
                .codigoBarra(request.getCodigoBarra())
                .categoria(request.getCategoria())
                .unidadMedida(request.getUnidadMedida())
                .build();

        return toResponse(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse update(Integer id, ProductoRequest request) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado"));

        if (request.getNombre() != null) {
            producto.setNombre(request.getNombre());
        }
        if (request.getDescripcion() != null) {
            producto.setDescripcion(request.getDescripcion());
        }
        if (request.getPrecioUnitario() != null) {
            producto.setPrecioUnitario(request.getPrecioUnitario());
        }
        if (request.getCodigoBarra() != null) {
            producto.setCodigoBarra(request.getCodigoBarra());
        }
        if (request.getCategoria() != null) {
            producto.setCategoria(request.getCategoria());
        }
        if (request.getUnidadMedida() != null) {
            producto.setUnidadMedida(request.getUnidadMedida());
        }

        return toResponse(productoRepository.save(producto));
    }

    @Transactional
    public void delete(Integer id) {
        if (!productoRepository.existsById(id)) {
            throw new EntityNotFoundException("Producto no encontrado");
        }
        productoRepository.deleteById(id);
    }

    private ProductoResponse toResponse(Producto producto) {
        return ProductoResponse.builder()
                .idProducto(producto.getIdProducto())
                .nombre(producto.getNombre())
                .descripcion(producto.getDescripcion())
                .precioUnitario(producto.getPrecioUnitario())
                .codigoBarra(producto.getCodigoBarra())
                .categoria(producto.getCategoria())
                .unidadMedida(producto.getUnidadMedida())
                .build();
    }
}

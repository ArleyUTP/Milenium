package com.milinium.bodega.modules.venta.services;

import com.milinium.bodega.models.Cliente;
import com.milinium.bodega.models.DetalleVenta;
import com.milinium.bodega.models.Producto;
import com.milinium.bodega.models.Usuario;
import com.milinium.bodega.models.Venta;
import com.milinium.bodega.modules.cliente.dto.ClienteResponse;
import com.milinium.bodega.modules.inventario.services.InventarioService;
import com.milinium.bodega.modules.producto.dto.ProductoResponse;
import com.milinium.bodega.modules.venta.dto.*;
import com.milinium.bodega.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VentaService {

    private final VentaRepository ventaRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final InventarioService inventarioService;

    public List<VentaResponse> findAll() {
        return ventaRepository.findAllByOrderByFechaHoraDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    public VentaResponse findById(Integer id) {
        return ventaRepository.findById(id)
                .map(this::toResponseWithDetails)
                .orElseThrow(() -> new EntityNotFoundException("Venta no encontrada"));
    }

    public List<VentaResponse> findByDateRange(LocalDateTime inicio, LocalDateTime fin) {
        return ventaRepository.findByDateRange(inicio, fin).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<DetalleVentaResponse> findDetallesByVentaId(Integer idVenta) {
        // Verificar que la venta existe
        ventaRepository.findById(idVenta)
                .orElseThrow(() -> new EntityNotFoundException("Venta no encontrada"));
        
        return detalleVentaRepository.findByVentaIdVenta(idVenta).stream()
                .map(this::toDetalleResponse)
                .toList();
    }

    @Transactional
    public CreateVentaResponse create(CreateVentaRequest request) {
        VentaRequest ventaRequest = request.getVenta();

        Cliente cliente = clienteRepository.findById(ventaRequest.getIdCliente())
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado"));

        Usuario usuario = usuarioRepository.findById(ventaRequest.getIdUsuario())
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

        Venta venta = Venta.builder()
                .cliente(cliente)
                .usuario(usuario)
                .fechaHora(LocalDateTime.now())
                .total(ventaRequest.getTotal())
                .metodoPago(ventaRequest.getMetodoPago() != null ? ventaRequest.getMetodoPago() : "Efectivo")
                .estado(ventaRequest.getEstado() != null ? ventaRequest.getEstado() : "Completada")
                .build();

        venta = ventaRepository.save(venta);

        List<DetalleVenta> detalles = new ArrayList<>();
        for (DetalleVentaRequest detalleRequest : request.getDetalles()) {
            Producto producto = productoRepository.findById(detalleRequest.getIdProducto())
                    .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado: " + detalleRequest.getIdProducto()));

            BigDecimal subtotal = detalleRequest.getSubtotal() != null
                    ? detalleRequest.getSubtotal()
                    : detalleRequest.getPrecioUnitario().multiply(BigDecimal.valueOf(detalleRequest.getCantidad()));

            DetalleVenta detalle = DetalleVenta.builder()
                    .venta(venta)
                    .producto(producto)
                    .cantidad(detalleRequest.getCantidad())
                    .precioUnitario(detalleRequest.getPrecioUnitario())
                    .subtotal(subtotal)
                    .build();

            detalles.add(detalleVentaRepository.save(detalle));
            inventarioService.decrementStock(producto.getIdProducto(), detalleRequest.getCantidad());
        }

        return CreateVentaResponse.builder()
                .venta(toResponse(venta))
                .detalles(detalles.stream().map(this::toDetalleResponse).toList())
                .build();
    }

    @Transactional
    public VentaResponse updateEstado(Integer id, String estado) {
        Venta venta = ventaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Venta no encontrada"));

        venta.setEstado(estado);
        return toResponse(ventaRepository.save(venta));
    }

    private VentaResponse toResponse(Venta venta) {
        ClienteResponse clienteResponse = null;
        if (venta.getCliente() != null) {
            clienteResponse = ClienteResponse.builder()
                    .idCliente(venta.getCliente().getIdCliente())
                    .nombre(venta.getCliente().getNombre())
                    .telefono(venta.getCliente().getTelefono())
                    .direccion(venta.getCliente().getDireccion())
                    .correo(venta.getCliente().getCorreo())
                    .build();
        }

        return VentaResponse.builder()
                .idVenta(venta.getIdVenta())
                .idCliente(venta.getCliente() != null ? venta.getCliente().getIdCliente() : null)
                .idUsuario(venta.getUsuario() != null ? venta.getUsuario().getIdUsuario() : null)
                .fechaHora(venta.getFechaHora())
                .total(venta.getTotal())
                .metodoPago(venta.getMetodoPago())
                .estado(venta.getEstado())
                .cliente(clienteResponse)
                .build();
    }

    private VentaResponse toResponseWithDetails(Venta venta) {
        VentaResponse response = toResponse(venta);
        List<DetalleVenta> detalles = detalleVentaRepository.findByVentaIdVenta(venta.getIdVenta());
        response.setDetalles(detalles.stream().map(this::toDetalleResponse).toList());
        return response;
    }

    private DetalleVentaResponse toDetalleResponse(DetalleVenta detalle) {
        ProductoResponse productoResponse = null;
        if (detalle.getProducto() != null) {
            productoResponse = ProductoResponse.builder()
                    .idProducto(detalle.getProducto().getIdProducto())
                    .nombre(detalle.getProducto().getNombre())
                    .descripcion(detalle.getProducto().getDescripcion())
                    .precioUnitario(detalle.getProducto().getPrecioUnitario())
                    .codigoBarra(detalle.getProducto().getCodigoBarra())
                    .categoria(detalle.getProducto().getCategoria())
                    .unidadMedida(detalle.getProducto().getUnidadMedida())
                    .build();
        }

        return DetalleVentaResponse.builder()
                .idDetalle(detalle.getIdDetalle())
                .idVenta(detalle.getVenta() != null ? detalle.getVenta().getIdVenta() : null)
                .idProducto(detalle.getProducto() != null ? detalle.getProducto().getIdProducto() : null)
                .cantidad(detalle.getCantidad())
                .precioUnitario(detalle.getPrecioUnitario())
                .subtotal(detalle.getSubtotal())
                .producto(productoResponse)
                .build();
    }
}

package com.milinium.bodega.config;

import com.milinium.bodega.models.Cliente;
import com.milinium.bodega.models.Inventario;
import com.milinium.bodega.models.Producto;
import com.milinium.bodega.models.Usuario;
import com.milinium.bodega.repository.ClienteRepository;
import com.milinium.bodega.repository.InventarioRepository;
import com.milinium.bodega.repository.ProductoRepository;
import com.milinium.bodega.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;
    private final InventarioRepository inventarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        initUsuarios();
        initClientes();
        initProductos();
    }

    private void initUsuarios() {
        if (usuarioRepository.count() == 0) {
            log.info("Inicializando usuarios de prueba...");

            Usuario dueno = Usuario.builder()
                    .nombre("Administrador Dueño")
                    .username("dueno")
                    .password(passwordEncoder.encode("dueno123"))
                    .rol("Dueño")
                    .fechaCreacion(LocalDateTime.now())
                    .build();
            usuarioRepository.save(dueno);

            Usuario vendedor = Usuario.builder()
                    .nombre("Vendedor Principal")
                    .username("vendedor")
                    .password(passwordEncoder.encode("vendedor123"))
                    .rol("Vendedor")
                    .fechaCreacion(LocalDateTime.now())
                    .build();
            usuarioRepository.save(vendedor);

            log.info("Usuarios creados: dueno/dueno123 y vendedor/vendedor123");
        } else {
            log.info("Usuarios ya existen, omitiendo inicialización");
        }
    }

    private void initClientes() {
        if (clienteRepository.count() == 0) {
            log.info("Inicializando clientes de prueba...");

            clienteRepository.save(Cliente.builder()
                    .nombre("Cliente General")
                    .telefono("999999999")
                    .direccion("Mostrador")
                    .correo("general@bodega.com")
                    .build());

            clienteRepository.save(Cliente.builder()
                    .nombre("María García")
                    .telefono("987654321")
                    .direccion("Av. San Martín 408")
                    .correo("maria@email.com")
                    .build());

            clienteRepository.save(Cliente.builder()
                    .nombre("José Pérez")
                    .telefono("912345678")
                    .direccion("Jr. Los Olivos 456")
                    .correo("jose@email.com")
                    .build());

            log.info("Clientes de prueba creados");
        }
    }

    private void initProductos() {
        if (productoRepository.count() == 0) {
            log.info("Inicializando productos de prueba...");

            Producto arroz = productoRepository.save(Producto.builder()
                    .nombre("Arroz Extra")
                    .descripcion("Arroz de primera calidad")
                    .precioUnitario(new BigDecimal("3.50"))
                    .codigoBarra("7750000001")
                    .categoria("Abarrotes")
                    .unidadMedida("kg")
                    .build());
            createInventario(arroz, 100, 20);

            Producto azucar = productoRepository.save(Producto.builder()
                    .nombre("Azúcar Blanca")
                    .descripcion("Azúcar refinada")
                    .precioUnitario(new BigDecimal("4.00"))
                    .codigoBarra("7750000002")
                    .categoria("Abarrotes")
                    .unidadMedida("kg")
                    .build());
            createInventario(azucar, 80, 15);

            Producto aceite = productoRepository.save(Producto.builder()
                    .nombre("Aceite Vegetal")
                    .descripcion("Aceite vegetal 1L")
                    .precioUnitario(new BigDecimal("8.50"))
                    .codigoBarra("7750000003")
                    .categoria("Abarrotes")
                    .unidadMedida("unidad")
                    .build());
            createInventario(aceite, 50, 10);

            Producto leche = productoRepository.save(Producto.builder()
                    .nombre("Leche Evaporada")
                    .descripcion("Leche evaporada en lata")
                    .precioUnitario(new BigDecimal("4.50"))
                    .codigoBarra("7750000004")
                    .categoria("Lácteos")
                    .unidadMedida("unidad")
                    .build());
            createInventario(leche, 60, 15);

            Producto fideos = productoRepository.save(Producto.builder()
                    .nombre("Fideos Spaghetti")
                    .descripcion("Fideos de 500g")
                    .precioUnitario(new BigDecimal("2.50"))
                    .codigoBarra("7750000005")
                    .categoria("Abarrotes")
                    .unidadMedida("paquete")
                    .build());
            createInventario(fideos, 70, 20);

            Producto atun = productoRepository.save(Producto.builder()
                    .nombre("Atún en Conserva")
                    .descripcion("Atún en aceite vegetal")
                    .precioUnitario(new BigDecimal("6.00"))
                    .codigoBarra("7750000006")
                    .categoria("Conservas")
                    .unidadMedida("unidad")
                    .build());
            createInventario(atun, 40, 10);

            Producto gaseosa = productoRepository.save(Producto.builder()
                    .nombre("Gaseosa Cola 2L")
                    .descripcion("Bebida gaseosa 2 litros")
                    .precioUnitario(new BigDecimal("7.00"))
                    .codigoBarra("7750000007")
                    .categoria("Bebidas")
                    .unidadMedida("unidad")
                    .build());
            createInventario(gaseosa, 30, 8);

            Producto agua = productoRepository.save(Producto.builder()
                    .nombre("Agua Mineral 625ml")
                    .descripcion("Agua mineral sin gas")
                    .precioUnitario(new BigDecimal("1.50"))
                    .codigoBarra("7750000008")
                    .categoria("Bebidas")
                    .unidadMedida("unidad")
                    .build());
            createInventario(agua, 100, 25);

            Producto jabon = productoRepository.save(Producto.builder()
                    .nombre("Jabón de Tocador")
                    .descripcion("Jabón antibacterial")
                    .precioUnitario(new BigDecimal("3.00"))
                    .codigoBarra("7750000009")
                    .categoria("Limpieza")
                    .unidadMedida("unidad")
                    .build());
            createInventario(jabon, 45, 10);

            Producto detergente = productoRepository.save(Producto.builder()
                    .nombre("Detergente 500g")
                    .descripcion("Detergente en polvo")
                    .precioUnitario(new BigDecimal("5.50"))
                    .codigoBarra("7750000010")
                    .categoria("Limpieza")
                    .unidadMedida("bolsa")
                    .build());
            createInventario(detergente, 35, 10);

            log.info("Productos e inventario de prueba creados");
        }
    }

    private void createInventario(Producto producto, int cantidad, int stockMinimo) {
        Inventario inv = Inventario.builder()
                .producto(producto)
                .cantidad(cantidad)
                .stockMinimo(stockMinimo)
                .ubicacion("Almacén Principal")
                .fechaActualizacion(LocalDateTime.now())
                .build();
        inventarioRepository.save(inv);
    }
}

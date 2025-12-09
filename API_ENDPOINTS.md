# Backend API - Bodega Milenium

## Base URL
```
http://localhost:8080
```

## Autenticación

### Login
```
POST /auth/login
Body: { "username": "string", "password": "string" }
Response: { "token": "string", "expiresAt": "datetime", "user": {...} }
```

## Endpoints API (requieren autenticación Bearer token)

### Productos
```
GET    /api/productos              - Lista todos los productos
GET    /api/productos/{id}         - Obtiene producto por ID
GET    /api/productos/search?q=    - Busca productos
GET    /api/productos/categoria/{categoria} - Filtra por categoría
POST   /api/productos              - Crea producto
PUT    /api/productos/{id}         - Actualiza producto
DELETE /api/productos/{id}         - Elimina producto
```

### Clientes
```
GET    /api/clientes               - Lista todos los clientes
GET    /api/clientes/{id}          - Obtiene cliente por ID
GET    /api/clientes/search?nombre= - Busca clientes por nombre
POST   /api/clientes               - Crea cliente
PUT    /api/clientes/{id}          - Actualiza cliente
DELETE /api/clientes/{id}          - Elimina cliente
```

### Inventario
```
GET    /api/inventario             - Lista todo el inventario
GET    /api/inventario/producto/{idProducto} - Obtiene por producto
GET    /api/inventario/low-stock   - Lista productos con stock bajo
GET    /api/inventario/out-of-stock - Lista productos sin stock
PUT    /api/inventario/{idProducto} - Actualiza stock
```

### Ventas
```
GET    /api/ventas                 - Lista todas las ventas
GET    /api/ventas/{id}            - Obtiene venta por ID con detalles
GET    /api/ventas/range?startDate=&endDate= - Ventas por rango de fechas
POST   /api/ventas                 - Crea venta con detalles
PATCH  /api/ventas/{id}/estado?estado= - Actualiza estado de venta
```

### Boletas
```
GET    /api/boletas                - Lista todas las boletas
GET    /api/boletas/{id}           - Obtiene boleta por ID
GET    /api/boletas/venta/{idVenta} - Obtiene boleta por venta
POST   /api/boletas                - Crea boleta para una venta
```

### Caja
```
GET    /api/caja/current           - Obtiene sesión actual
GET    /api/caja/sessions          - Lista todas las sesiones
GET    /api/caja/sessions/{id}     - Obtiene sesión por ID
POST   /api/caja/open              - Abre nueva sesión de caja
POST   /api/caja/{idSesion}/close  - Cierra sesión de caja
```

### Reportes
```
GET    /api/reportes/sales?startDate=&endDate= - Datos de ventas por fecha
GET    /api/reportes/top-products?startDate=&endDate= - Productos más vendidos
```

## Estructura del Proyecto Backend

```
backend/
├── src/main/java/com/milinium/bodega/
│   ├── BodegaApplication.java
│   ├── config/
│   │   ├── SecurityConfig.java
│   │   └── GlobalExceptionHandler.java
│   ├── models/
│   │   ├── Usuario.java
│   │   ├── Producto.java
│   │   ├── Cliente.java
│   │   ├── Venta.java
│   │   ├── DetalleVenta.java
│   │   ├── Boleta.java
│   │   ├── Inventario.java
│   │   ├── SesionCaja.java
│   │   └── Reporte.java
│   ├── repository/
│   │   ├── UsuarioRepository.java
│   │   ├── ProductoRepository.java
│   │   ├── ClienteRepository.java
│   │   ├── VentaRepository.java
│   │   ├── DetalleVentaRepository.java
│   │   ├── BoletaRepository.java
│   │   ├── InventarioRepository.java
│   │   ├── SesionCajaRepository.java
│   │   └── ReporteRepository.java
│   └── modules/
│       ├── auth/
│       │   ├── controllers/AuthController.java
│       │   └── services/
│       ├── producto/
│       │   ├── controllers/ProductoController.java
│       │   ├── services/ProductoService.java
│       │   └── dto/
│       ├── cliente/
│       │   ├── controllers/ClienteController.java
│       │   ├── services/ClienteService.java
│       │   └── dto/
│       ├── venta/
│       │   ├── controllers/VentaController.java
│       │   ├── services/VentaService.java
│       │   └── dto/
│       ├── boleta/
│       │   ├── controllers/BoletaController.java
│       │   ├── services/BoletaService.java
│       │   └── dto/
│       ├── inventario/
│       │   ├── controllers/InventarioController.java
│       │   ├── services/InventarioService.java
│       │   └── dto/
│       ├── caja/
│       │   ├── controllers/CajaController.java
│       │   ├── services/CajaService.java
│       │   └── dto/
│       └── reporte/
│           ├── controllers/ReporteController.java
│           ├── services/ReporteService.java
│           └── dto/
```

## Cómo ejecutar

### Backend (Spring Boot)
```bash
cd backend
./mvnw spring-boot:run
```

### Frontend (React + Vite)
```bash
cd frontEnd
npm install
npm run dev
```

## Credenciales de prueba
- **Administrador:** usuario: `dueno` / contraseña: `dueno123`
- **Vendedor:** usuario: `vendedor` / contraseña: `vendedor123`

## Tecnologías utilizadas

### Backend
- Java 21
- Spring Boot 3.4.1
- Spring Security + OAuth2 Resource Server
- Spring Data JPA
- PostgreSQL (Supabase)
- JWT para autenticación
- Lombok

### Frontend
- React 18
- TypeScript
- Vite
- Tailwind CSS
- React Router

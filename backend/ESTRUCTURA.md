# 🏗️ Estructura Visual del Proyecto

## Arquitectura Completa del Sistema

```
┌─────────────────────────────────────────────────────────────────┐
│                      CLIENT (Navegador/Postman)                  │
└─────────────────────────────┬───────────────────────────────────┘
                              │
                    HTTP Request/Response
                              │
┌─────────────────────────────▼───────────────────────────────────┐
│           REST API LAYER - ProductoController                    │
│  (ProductoController.java - @RestController)                    │
│                                                                   │
│  GET    /api/v1/productos                                        │
│  POST   /api/v1/productos                                        │
│  GET    /api/v1/productos/{id}                                   │
│  PUT    /api/v1/productos/{id}                                   │
│  DELETE /api/v1/productos/{id}                                   │
│  GET    /api/v1/productos/buscar/nombre                          │
│  GET    /api/v1/productos/buscar/precio                          │
│  GET    /api/v1/productos/stock/disponible                       │
│  GET    /api/v1/productos/stock/bajo                             │
│  GET    /api/v1/productos/estadisticas                           │
└─────────────────────────────┬───────────────────────────────────┘
                              │
                    validar y delegar
                              │
┌─────────────────────────────▼───────────────────────────────────┐
│      BUSINESS LOGIC LAYER - ProductoService                      │
│  (IProductoService interface + ProductoService implementation)  │
│                                                                   │
│  ├─ Validaciones de Negocio                                      │
│  ├─ Transformación (Entity ↔ DTO)                               │
│  ├─ Transacciones (@Transactional)                              │
│  ├─ Logging (SLF4J)                                             │
│  └─ Manejo de Excepciones                                       │
└─────────────────────────────┬───────────────────────────────────┘
                              │
                    ejecutar consultas
                              │
┌─────────────────────────────▼───────────────────────────────────┐
│        DATA ACCESS LAYER - ProductoRepository                    │
│  (extends JpaRepository<Producto, Long>)                         │
│                                                                   │
│  Métodos CRUD:                          Métodos Personalizados: │
│  ├─ save()                              ├─ findByNombreIgnoreCase│
│  ├─ findById()                          ├─ findByPrecioRange    │
│  ├─ findAll()                           ├─ findProductosConStock│
│  ├─ delete()                            └─ findProductosBajoStock│
│  └─ exists()                                                     │
└─────────────────────────────┬───────────────────────────────────┘
                              │
                    JPA/Hibernate
                   (mapea a SQL)
                              │
┌─────────────────────────────▼───────────────────────────────────┐
│            DATABASE LAYER - PostgreSQL                            │
│                                                                   │
│  Tabla: productos                                                │
│  ├─ id (BIGSERIAL PRIMARY KEY)                                  │
│  ├─ nombre (VARCHAR 100)                                        │
│  ├─ descripcion (TEXT)                                          │
│  ├─ precio (NUMERIC 19,2)                                       │
│  ├─ stock (INTEGER)                                             │
│  ├─ fecha_creacion (TIMESTAMP)                                  │
│  └─ fecha_actualizacion (TIMESTAMP)                             │
│                                                                   │
│  Índices:                                                        │
│  ├─ idx_productos_nombre                                        │
│  ├─ idx_productos_precio                                        │
│  └─ idx_productos_stock                                         │
└─────────────────────────────────────────────────────────────────┘
```

## Flujo de Datos (Ejemplo: Crear Producto)

```
1. Cliente HTTP (Postman/cURL)
   ├─ Envía: POST /api/v1/productos
   └─ Body: { nombre: "Laptop", descripcion: "...", precio: 999.99, stock: 50 }
   
2. ProductoController
   ├─ Recibe solicitud HTTP
   ├─ Spring valida @Valid @RequestBody ProductoDTO
   │  ├─ @NotBlank nombre
   │  ├─ @Positive precio
   │  └─ @Min stock
   ├─ Llama: IProductoService.crear(ProductoDTO)
   └─ Retorna: ResponseEntity.status(201).body(producto)
   
3. ProductoService
   ├─ Ejecuta: validarProductoDTO(dto)
   ├─ Ejecuta: validarDuplicado(nombre)
   ├─ Transforma: ProductoDTO → Producto (Entity)
   ├─ Llama: ProductoRepository.save(producto)
   ├─ Recibe: Producto persistida con ID
   ├─ Transforma: Producto → ProductoDTO
   └─ Retorna: ProductoDTO
   
4. ProductoRepository (JPA)
   ├─ Detecta: INSERT (nuevo registro)
   ├─ Genera SQL: INSERT INTO productos (nombre, ...) VALUES (?, ...)
   ├─ Ejecuciones: @PrePersist en Entity
   │  └─ Set fechaCreacion = NOW()
   ├─ Envía: SQL a PostgreSQL
   ├─ Recibe: Entidad con ID asignado
   └─ Retorna: Producto persistida
   
5. PostgreSQL
   ├─ Recibe: SQL INSERT
   ├─ Valida: Constraints (NOT NULL, UNIQUE, etc)
   ├─ Ejecuta: INSERT en tabla productos
   ├─ Genera: SEQUENCE para ID
   ├─ Registra: En índices
   └─ Retorna: Éxito
   
6. Respuesta al Cliente
   ├─ Status: 201 Created
   ├─ Headers: Content-Type: application/json
   └─ Body: {id: 1, nombre: "Laptop", descripcion: "...", ...}
```

## Estructura de Carpetas Detallada

```
backend/
│
├── 📄 pom.xml                          # Gestión de dependencias Maven
│   ├─ Spring Boot 3.2
│   ├─ Spring Data JPA
│   ├─ PostgreSQL Driver
│   ├─ Lombok
│   ├─ SpringDoc OpenAPI (Swagger)
│   └─ Validation API
│
├── 📄 README.md                        # Documentación principal
│   ├─ Requisitos
│   ├─ Instalación paso a paso
│   ├─ Ejecución
│   ├─ Todos los endpoints
│   ├─ Ejemplos de uso
│   └─ Troubleshooting
│
├── 📄 QUICKSTART.md                    # Inicio rápido (5 minutos)
├── 📄 ARQUITECTURA.md                  # Arquitectura MVC + SOLID
├── 📄 MEJORES_PRACTICAS.md             # Convenciones de código
├── 📄 SUMMARY.md                       # Resumen del proyecto
│
├── 📄 .gitignore                       # Archivos a ignorar en Git
├── 📄 .env.example                     # Variables de entorno (plantilla)
├── 📄 init-db.sql                      # Script SQL para inicializar BD
├── 📄 Productos-API.postman_collection.json  # Colección para Postman
│
└── src/
    └── main/
        ├── java/com/utec/productos/
        │   │
        │   ├── 📄 ProductosApplication.java
        │   │   └─ Clase principal (@SpringBootApplication)
        │   │
        │   ├── 📁 entity/
        │   │   └── Producto.java
        │   │       ├─ @Entity
        │   │       ├─ Mapeo JPA a tabla "productos"
        │   │       ├─ @PrePersist y @PreUpdate
        │   │       └─ Campos: id, nombre, descripcion, precio, stock,
        │   │          fecha_creacion, fecha_actualizacion
        │   │
        │   ├── 📁 dto/
        │   │   └── ProductoDTO.java
        │   │       ├─ @NotBlank, @Positive, @Min validations
        │   │       ├─ @Schema anotaciones para Swagger
        │   │       └─ Transferencia entre capas
        │   │
        │   ├── 📁 repository/
        │   │   └── ProductoRepository.java
        │   │       ├─ extends JpaRepository<Producto, Long>
        │   │       ├─ @Repository
        │   │       ├─ Métodos CRUD automáticos
        │   │       ├─ findByNombreIgnoreCaseContaining(String)
        │   │       ├─ existsByNombreIgnoreCase(String)
        │   │       ├─ findByPrecioRange(@Query)
        │   │       ├─ findProductosConStock(@Query)
        │   │       └─ findProductosBajoStock(@Query)
        │   │
        │   ├── 📁 service/
        │   │   ├── IProductoService.java
        │   │   │   ├─ Interfaz con contrato de servicio
        │   │   │   ├─ obtenerTodos()
        │   │   │   ├─ obtenerPorId(Long)
        │   │   │   ├─ crear(ProductoDTO)
        │   │   │   ├─ actualizar(Long, ProductoDTO)
        │   │   │   ├─ eliminar(Long)
        │   │   │   ├─ buscarPorNombre(String)
        │   │   │   ├─ buscarPorPrecio(BigDecimal, BigDecimal)
        │   │   │   ├─ obtenerProductosConStock()
        │   │   │   └─ obtenerProductosBajoStock(Integer)
        │   │   │
        │   │   └── ProductoService.java
        │   │       ├─ @Service
        │   │       ├─ @Transactional
        │   │       ├─ @Slf4j (logging)
        │   │       ├─ implements IProductoService
        │   │       ├─ Inyecta ProductoRepository
        │   │       ├─ Métodos con validaciones de negocio
        │   │       ├─ Conversión Entity ↔ DTO
        │   │       └─ Métodos privados de validación
        │   │
        │   ├── 📁 controller/
        │   │   └── ProductoController.java
        │   │       ├─ @RestController
        │   │       ├─ @RequestMapping("/api/v1/productos")
        │   │       ├─ @Tag(name="Productos") para Swagger
        │   │       ├─ Inyecta IProductoService
        │   │       ├─ GET /api/v1/productos
        │   │       ├─ POST /api/v1/productos
        │   │       ├─ GET /api/v1/productos/{id}
        │   │       ├─ PUT /api/v1/productos/{id}
        │   │       ├─ DELETE /api/v1/productos/{id}
        │   │       ├─ GET /api/v1/productos/buscar/nombre
        │   │       ├─ GET /api/v1/productos/buscar/precio
        │   │       ├─ GET /api/v1/productos/stock/disponible
        │   │       ├─ GET /api/v1/productos/stock/bajo
        │   │       └─ GET /api/v1/productos/estadisticas
        │   │
        │   ├── 📁 exception/
        │   │   ├── GlobalExceptionHandler.java
        │   │   │   ├─ @RestControllerAdvice
        │   │   │   ├─ @ExceptionHandler(ProductoNoEncontradoException)
        │   │   │   ├─ @ExceptionHandler(ProductoValidacionException)
        │   │   │   ├─ @ExceptionHandler(MethodArgumentNotValidException)
        │   │   │   └─ @ExceptionHandler(Exception) - fallback
        │   │   │
        │   │   ├── ProductoNoEncontradoException.java
        │   │   │   └─ extends RuntimeException
        │   │   │
        │   │   └── ProductoValidacionException.java
        │   │       └─ extends RuntimeException
        │   │
        │   └── 📁 config/
        │       └── OpenAPIConfig.java
        │           ├─ @Configuration
        │           ├─ @Bean public OpenAPI myOpenAPI()
        │           ├─ Configuración de Swagger/OpenAPI 3.0
        │           ├─ Título, descripción, versión
        │           ├─ Información de contacto
        │           └─ URLs de servidores (dev/prod)
        │
        └── resources/
            ├── application.yml
            │   ├─ spring.datasource.url (PostgreSQL)
            │   ├─ spring.jpa.hibernate.ddl-auto
            │   ├─ spring.jackson (serialización JSON)
            │   ├─ server.port
            │   ├─ logging levels
            │   └─ springdoc.swagger-ui (Swagger config)
            │
            ├── application-dev.yml
            │   ├─ Configuración para desarrollo
            │   ├─ ddl-auto: create-drop
            │   └─ show-sql: true
            │
            └── application-prod.yml
                ├─ Configuración para producción
                ├─ ddl-auto: validate
                ├─ Variables de entorno
                └─ Logging optimizado
```

## Conexiones entre Componentes

```
ProductoController
    ↓
    Inyecta → IProductoService
                ↓
                Implementada por → ProductoService
                    ↓
                    Inyecta → ProductoRepository
                                ↓
                                extends → JpaRepository<Producto, Long>
                                    ↓
                                    Mapea a → PostgreSQL (tabla productos)

Validaciones:
    ProductoController (@Valid) 
        ↓ ProductoDTO validation
    ProductoService (validaciones de negocio)
        ↓
    GlobalExceptionHandler (maneja excepciones)

Documentación:
    OpenAPIConfig (@Bean OpenAPI)
        ↓
    ProductoController (@Tag, @Operation, @ApiResponse)
        ↓
    ProductoDTO (@Schema, validaciones)
        ↓
    Swagger UI (http://localhost:8080/swagger-ui.html)
```

## Ciclo de Vida de la Aplicación

```
1. Inicio
   ├─ Spring Boot carga ProductosApplication
   ├─ Inicializa contexto de Spring
   ├─ Conecta a PostgreSQL (DataSource)
   ├─ Crea beans (Controllers, Services, Repositories)
   ├─ Configura Swagger/OpenAPI
   └─ Inicia servidor en puerto 8080

2. Request HTTP llega
   ├─ DispatcherServlet lo recibe
   ├─ Mapea a ProductoController
   ├─ Spring valida @Valid @RequestBody
   ├─ Llama método del controller
   └─ Delegación a ProductoService

3. Servicio procesa
   ├─ Validaciones de negocio
   ├─ Transacción iniciada (@Transactional)
   ├─ Llama ProductoRepository
   ├─ JPA genera SQL
   ├─ Ejecuta en PostgreSQL
   ├─ Cierra transacción
   └─ Convierte Entity a DTO

4. Response al cliente
   ├─ Serializa DTO a JSON
   ├─ Agrega headers HTTP
   ├─ Retorna status code
   └─ Envía al cliente

5. Excepciones (si ocurren)
   ├─ GlobalExceptionHandler captura
   ├─ Genera respuesta de error
   ├─ Retorna status 4xx o 5xx
   └─ Loguea error
```

---

**Última actualización**: Enero 2024

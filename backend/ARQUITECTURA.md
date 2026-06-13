# 🏛️ Arquitectura y Principios SOLID en Productos API

## 📚 Tabla de Contenidos

1. [Arquitectura MVC](#arquitectura-mvc)
2. [Principios SOLID](#principios-solid)
3. [Estructura de Capas](#estructura-de-capas)
4. [Patrones de Diseño](#patrones-de-diseño)

---

## 🎯 Arquitectura MVC

La aplicación sigue el patrón **Model-View-Controller (MVC)**, separando la lógica en tres capas principales:

### Componentes Principales

```
┌────────────────────────────────────────────────────────┐
│                     PRESENTATION LAYER                 │
│  Controllers (REST API - ProductoController)          │
│  ├─ Maneja solicitudes HTTP                           │
│  ├─ Valida entrada de datos                           │
│  └─ Retorna respuestas formateadas                    │
└────────────────────┬─────────────────────────────────┘
                     │
┌────────────────────▼─────────────────────────────────┐
│                   BUSINESS LOGIC LAYER                │
│  Services (ProductoService implements IProductoService)│
│  ├─ Implementa reglas de negocio                     │
│  ├─ Realiza validaciones de datos                    │
│  ├─ Coordina operaciones                             │
│  └─ Maneja transacciones                             │
└────────────────────┬─────────────────────────────────┘
                     │
┌────────────────────▼─────────────────────────────────┐
│                  DATA ACCESS LAYER                    │
│  Repositories (ProductoRepository extends JpaRepository)│
│  ├─ Accede a la base de datos                        │
│  ├─ Ejecuta queries personalizadas                   │
│  └─ Mapea entidades ORM                              │
└────────────────────┬─────────────────────────────────┘
                     │
┌────────────────────▼─────────────────────────────────┐
│                  DATABASE LAYER                       │
│  PostgreSQL (tabla: productos)                        │
└─────────────────────────────────────────────────────┘
```

### Flujo de una Solicitud

```
1. Cliente HTTP
   ↓
2. ProductoController (recibe GET /api/v1/productos)
   ↓
3. IProductoService.obtenerTodos()
   ↓
4. ProductoService (lógica de negocio)
   ↓
5. ProductoRepository (JPA)
   ↓
6. PostgreSQL (consulta SQL generada)
   ↓
7. Resultado → ProductoDTO → JSON → Cliente
```

---

## 💡 Principios SOLID

### 1. **S - Single Responsibility Principle (SRP)**

**Definición**: Una clase debe tener una única razón para cambiar (una única responsabilidad).

#### Aplicación en el Proyecto

**✅ CORRECTO - Responsabilidades Bien Definidas**

```
ProductoEntity
  └─ Responsabilidad: Representar datos del producto
  └─ Cambiar solo si cambia la estructura de datos

ProductoDTO
  └─ Responsabilidad: Transferir datos entre capas
  └─ Cambiar solo si cambia la estructura de transferencia

ProductoRepository
  └─ Responsabilidad: Acceso a datos
  └─ Cambiar solo si cambia la estrategia de persistencia

ProductoService
  └─ Responsabilidad: Lógica de negocio
  └─ Cambiar solo si cambian las reglas de negocio

ProductoController
  └─ Responsabilidad: Manejar requests HTTP
  └─ Cambiar solo si cambia la API REST
```

**Ejemplo de SRP en ProductoService**:

```java
@Service
@Transactional
public class ProductoService implements IProductoService {
    
    // Responsabilidad: Implementar lógica de negocio de productos
    @Override
    public ProductoDTO crear(ProductoDTO productoDTO) {
        validarProductoDTO(productoDTO);  // Validación
        validarDuplicado(productoDTO.getNombre());  // Regla de negocio
        // ... lógica de creación
    }
}
```

### 2. **O - Open/Closed Principle (OCP)**

**Definición**: Las clases deben estar abiertas para extensión pero cerradas para modificación.

#### Aplicación en el Proyecto

**✅ ABIERTA PARA EXTENSIÓN mediante Interfaz**

```java
// Interfaz que define el contrato
public interface IProductoService {
    ProductoDTO crear(ProductoDTO productoDTO);
    ProductoDTO obtenerPorId(Long id);
    // ... otros métodos
}

// Implementación actual
@Service
public class ProductoService implements IProductoService {
    // Implementación
}

// Posible extensión futura sin modificar nada existente
@Service
public class ProductoServiceCacheDecorator implements IProductoService {
    private final IProductoService delegado;
    
    @Override
    public ProductoDTO obtenerPorId(Long id) {
        // Agregar lógica de caché sin modificar ProductoService
        return delegado.obtenerPorId(id);
    }
}
```

**Ejemplo en el Controlador**:

```java
@RestController
@RequestMapping("/api/v1/productos")
public class ProductoController {
    // Depende de la interfaz, no de la implementación
    private final IProductoService productoService;
    
    // Inyección mediante constructor (abierta para extensión)
    public ProductoController(IProductoService productoService) {
        this.productoService = productoService;
    }
}
```

### 3. **L - Liskov Substitution Principle (LSP)**

**Definición**: Los objetos de una subclase deben poder reemplazar a los de la clase base sin alterar el comportamiento.

#### Aplicación en el Proyecto

**✅ IMPLEMENTACIÓN CORRECTA DE INTERFAZ**

```java
// Interface
public interface IProductoService {
    ProductoDTO crear(ProductoDTO productoDTO) 
        throws ProductoValidacionException;
}

// Implementación que cumple el contrato
@Service
public class ProductoService implements IProductoService {
    @Override
    public ProductoDTO crear(ProductoDTO productoDTO) {
        // Cumple con la interfaz
        // Lanza la excepción si es necesario
        // Retorna ProductoDTO si es exitoso
    }
}

// Uso: podría cambiar de ProductoService a cualquier otra 
// implementación de IProductoService sin problemas
```

**Excepciones Personalizadas que Extienden Correctamente**:

```java
// Todas extienden RuntimeException, mantienen el contrato
public class ProductoNoEncontradoException extends RuntimeException {}
public class ProductoValidacionException extends RuntimeException {}
```

### 4. **I - Interface Segregation Principle (ISP)**

**Definición**: No obligar a una clase a implementar métodos que no necesita.

#### Aplicación en el Proyecto

**✅ INTERFAZ ESPECÍFICA Y COHESIVA**

```java
// En lugar de una interfaz gigante con TODO,
// tenemos IProductoService con métodos específicos de productos
public interface IProductoService {
    
    // Solo métodos relacionados con gestión de productos
    List<ProductoDTO> obtenerTodos();
    ProductoDTO obtenerPorId(Long id);
    ProductoDTO crear(ProductoDTO productoDTO);
    ProductoDTO actualizar(Long id, ProductoDTO productoDTO);
    void eliminar(Long id);
    
    // Búsquedas específicas de productos
    List<ProductoDTO> buscarPorNombre(String nombre);
    List<ProductoDTO> buscarPorPrecio(BigDecimal precioMin, BigDecimal precioMax);
}

// Esto permite implementaciones específicas sin métodos innecesarios
```

**DTOs Específicos**:

```java
// En lugar de un DTO gigante, tenemos:
@Data
public class ProductoDTO {
    // Solo datos de producto
    private Long id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private Integer stock;
}

// Si necesitáramos un DTO para reportes, sería diferente:
@Data
public class ProductoReporteDTO {
    private Long id;
    private String nombre;
    private BigDecimal precio;
    // Solo campos necesarios para reportes
}
```

### 5. **D - Dependency Inversion Principle (DIP)**

**Definición**: Depender de abstracciones, no de implementaciones concretas.

#### Aplicación en el Proyecto

**✅ INYECCIÓN DE DEPENDENCIAS**

```java
// Controlador depende de interfaz, no de implementación
@RestController
public class ProductoController {
    private final IProductoService productoService;  // ← Interfaz
    
    public ProductoController(IProductoService productoService) {
        this.productoService = productoService;
    }
}

// Servicio depende de interfaz Repository, no de implementación
@Service
public class ProductoService implements IProductoService {
    private final ProductoRepository productoRepository;  // ← Abstracción JPA
    
    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }
}

// Repository extiende JpaRepository (abstracción)
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    // Query methods
}
```

**Diagrama de Dependencias**:

```
ProductoController
    │
    └─→ IProductoService (interfaz) ← ProductoService (implementación)
            │
            └─→ ProductoRepository ← ProductoRepository interface
                    │
                    └─→ JpaRepository (Spring Framework)
```

---

## 📐 Estructura de Capas

### Layer 1: Entity (Modelo de Datos)

```java
@Entity
@Table(name = "productos")
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String nombre;
    
    // Mapeada automáticamente a la tabla por JPA/Hibernate
}
```

### Layer 2: DTO (Transferencia de Datos)

```java
public class ProductoDTO {
    @NotBlank(message = "...")
    @Schema(description = "Nombre del producto")
    private String nombre;
    
    // Validaciones y documentación para API
}
```

### Layer 3: Repository (Acceso a Datos)

```java
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByNombreIgnoreCaseContaining(String nombre);
    // Métodos para consultar la BD
}
```

### Layer 4: Service (Lógica de Negocio)

```java
@Service
@Transactional
public class ProductoService implements IProductoService {
    private final ProductoRepository repository;
    
    @Override
    public ProductoDTO crear(ProductoDTO productoDTO) {
        // Validaciones
        // Transformación
        // Persistencia
        // Retorno
    }
}
```

### Layer 5: Controller (Presentación)

```java
@RestController
@RequestMapping("/api/v1/productos")
public class ProductoController {
    private final IProductoService service;
    
    @PostMapping
    public ResponseEntity<ProductoDTO> crear(@Valid @RequestBody ProductoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.crear(dto));
    }
}
```

---

## 🎨 Patrones de Diseño Utilizados

### 1. **Dependency Injection (DI)**
- Inyección mediante constructor
- Gestión automática por Spring
- Facilita testing y flexibilidad

### 2. **Repository Pattern**
- Abstrae acceso a datos
- JpaRepository proporciona CRUD automático
- Métodos personalizados para consultas

### 3. **Service Pattern**
- Encapsula lógica de negocio
- Reutilizable desde diferentes controladores
- Transacciones ACID

### 4. **DTO Pattern**
- Transferencia de datos entre capas
- Validaciones en el request
- Documentación con Swagger

### 5. **Exception Handling**
- Excepciones personalizadas por caso
- Global exception handler
- Respuestas consistentes

### 6. **Factory Pattern** (implícito)
- Conversión Entity → DTO mediante método privado
- Fácil cambio de lógica de conversión

---

## 🔄 Ciclo de Vida de una Solicitud CRUD

### Crear Producto (POST)

```
1. Cliente envía:
   POST /api/v1/productos
   { nombre: "Laptop", descripcion: "...", precio: 899.99, stock: 50 }

2. ProductoController.crear()
   └─ Recibe ProductoDTO (validado por @Valid)

3. ProductoService.crear()
   ├─ Valida ProductoDTO
   ├─ Valida duplicado (business rule)
   ├─ Crea entidad Producto
   ├─ Llama productoRepository.save()
   └─ Convierte Entity a DTO

4. ProductoRepository.save()
   ├─ JPA determina si INSERT u UPDATE
   ├─ Ejecuta INSERT en PostgreSQL
   └─ Retorna entidad persistida

5. Respuesta:
   201 Created
   { id: 1, nombre: "Laptop", ... }
```

### Obtener Producto (GET)

```
1. Cliente envía:
   GET /api/v1/productos/1

2. ProductoController.obtenerPorId(1)
   └─ Llama service.obtenerPorId(1)

3. ProductoService.obtenerPorId(1)
   ├─ Valida ID
   ├─ Llama repository.findById(1)
   └─ Convierte Entity a DTO

4. ProductoRepository.findById(1)
   ├─ Ejecuta SELECT en PostgreSQL
   └─ Retorna Optional<Producto>

5. Respuesta:
   200 OK
   { id: 1, nombre: "Laptop", ... }
```

---

## ✅ Beneficios de esta Arquitectura

1. **Mantenibilidad**: Código bien organizado y fácil de entender
2. **Testabilidad**: Cada capa puede testearse independientemente
3. **Escalabilidad**: Fácil agregar nuevas funcionalidades
4. **Flexibilidad**: Cambiar implementaciones sin afectar otras capas
5. **Reutilización**: Servicios y repositories reutilizables
6. **Consistencia**: Manejo de errores centralizado
7. **Documentación**: Swagger genera documentación automática

---

## 🚀 Extensiones Futuras (Manteniendo SOLID)

### Agregar Caché Manteniendo OCP

```java
@Service
public class ProductoServiceCached implements IProductoService {
    private final ProductoService delegate;
    private final CacheManager cacheManager;
    
    @Override
    public ProductoDTO obtenerPorId(Long id) {
        // Agregar lógica de caché sin modificar ProductoService
    }
}
```

### Agregar Auditoría Manteniendo SRP

```java
@Aspect
@Component
public class AuditoriaAspect {
    // Auditar cambios sin tocar la lógica de negocio
    @Before("@annotation(Auditable)")
    public void audit(JoinPoint joinPoint) {
        // Registrar cambios
    }
}
```

### Agregar Seguridad Manteniendo DIP

```java
@RestController
@RequestMapping("/api/v1/productos")
public class ProductoController {
    // Agregar @PreAuthorize sin tocar la lógica
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(Long id) { ... }
}
```

---

## 📚 Recursos Adicionales

- [SOLID Principles - Uncle Bob](https://en.wikipedia.org/wiki/SOLID)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [JPA/Hibernate Guide](https://docs.oracle.com/cd/E21674_01/web.1156/e16439/toc.htm)
- [RESTful API Design](https://restfulapi.net/)
- [OpenAPI 3.0 Specification](https://spec.openapis.org/oas/v3.0.3)

---

**Última actualización**: Enero 2024

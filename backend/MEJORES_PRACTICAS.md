# 📖 Mejores Prácticas de Desarrollo

## 🏗️ Convenciones de Código

### Nombres de Clases

```java
// Controllers
ProductoController

// Services
ProductoService          // Implementación
IProductoService         // Interfaz

// Repositories
ProductoRepository

// DTOs
ProductoDTO

// Entities
Producto

// Exceptions
ProductoNoEncontradoException
ProductoValidacionException

// Config
OpenAPIConfig
```

### Nombres de Métodos

```java
// Getters
public List<ProductoDTO> obtenerTodos()
public ProductoDTO obtenerPorId(Long id)

// Setters
public void actualizar(Long id, ProductoDTO dto)

// Buscadores
public List<ProductoDTO> buscarPorNombre(String nombre)
public List<ProductoDTO> buscarPorPrecio(BigDecimal min, BigDecimal max)

// Validadores (privados)
private void validarProductoDTO(ProductoDTO dto)
private void validarDuplicado(String nombre)
```

---

## 📝 Estructura de Métodos

### Servicio - Método de Creación

```java
@Override
public ProductoDTO crear(ProductoDTO productoDTO) {
    // 1. Log de entrada
    log.info("Creando nuevo producto: {}", productoDTO.getNombre());
    
    // 2. Validaciones de entrada
    validarProductoDTO(productoDTO);
    validarDuplicado(productoDTO.getNombre());
    
    // 3. Transformación de datos
    Producto producto = Producto.builder()
            .nombre(productoDTO.getNombre().trim())
            .descripcion(productoDTO.getDescripcion().trim())
            .precio(productoDTO.getPrecio())
            .stock(productoDTO.getStock())
            .build();
    
    // 4. Operación de persistencia
    Producto productoGuardado = productoRepository.save(producto);
    
    // 5. Log de éxito
    log.info("Producto creado exitosamente con ID: {}", productoGuardado.getId());
    
    // 6. Transformación de retorno
    return convertirADTO(productoGuardado);
}
```

### Controlador - Endpoint

```java
@GetMapping("/{id}")
@Operation(summary = "...", description = "...")
@ApiResponse(responseCode = "200", description = "...")
public ResponseEntity<ProductoDTO> obtenerPorId(
        @PathVariable
        @Parameter(description = "ID del producto")
        Long id) {
    
    // 1. Log
    log.info("GET /api/v1/productos/{}", id);
    
    // 2. Delegación al servicio
    ProductoDTO producto = productoService.obtenerPorId(id);
    
    // 3. Retorno con status HTTP apropiado
    return ResponseEntity.ok(producto);
}
```

---

## ✅ Validación en Capas

### Capa Controller (Validación Automática)

```java
@PostMapping
public ResponseEntity<ProductoDTO> crear(
        @Valid @RequestBody ProductoDTO productoDTO) {
    // Spring valida automáticamente usando anotaciones de Bean Validation
    // Si falla, devuelve 422 Unprocessable Entity
    return ResponseEntity.status(HttpStatus.CREATED)
            .body(productoService.crear(productoDTO));
}
```

### Capa Service (Validación de Negocio)

```java
@Override
public ProductoDTO crear(ProductoDTO productoDTO) {
    // Validaciones adicionales de negocio
    validarProductoDTO(productoDTO);
    validarDuplicado(productoDTO.getNombre());
    
    // Lanzar excepciones personalizadas si es necesario
    // Estas son capturadas por GlobalExceptionHandler
}
```

---

## 🔍 Logging Estándar

```java
// Inyectar logger
@Slf4j
public class ProductoService {
    
    // Niveles de Log
    
    // INFO - Operaciones normales
    log.info("Creando nuevo producto: {}", nombre);
    
    // DEBUG - Información detallada para debugging
    log.debug("Validando producto: {}", productoDTO);
    
    // WARN - Situaciones inesperadas pero no fatales
    log.warn("Producto no encontrado con ID: {}", id);
    
    // ERROR - Errores que no previenen ejecución
    log.error("Error al guardar producto: ", exception);
}
```

---

## 🎯 Manejo de Excepciones

### Excepciones Personalizadas

```java
// Siempre crear excepciones específicas
public class ProductoNoEncontradoException extends RuntimeException {
    public ProductoNoEncontradoException(Long id) {
        super("Producto con ID " + id + " no encontrado");
    }
}

// Lanzar con claridad
if (!productoRepository.existsById(id)) {
    throw new ProductoNoEncontradoException(id);
}
```

### Global Exception Handler

```java
// Centralizar manejo de excepciones
@ExceptionHandler(ProductoNoEncontradoException.class)
public ResponseEntity<Map<String, Object>> handleProductoNoEncontrado(
        ProductoNoEncontradoException ex,
        WebRequest request) {
    
    Map<String, Object> errorDetails = new HashMap<>();
    errorDetails.put("timestamp", LocalDateTime.now());
    errorDetails.put("status", HttpStatus.NOT_FOUND.value());
    errorDetails.put("error", "Producto No Encontrado");
    errorDetails.put("message", ex.getMessage());
    
    return new ResponseEntity<>(errorDetails, HttpStatus.NOT_FOUND);
}
```

---

## 📊 DTOs - Transferencia de Datos

```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Modelo de Producto")
public class ProductoDTO {
    
    // Validaciones de entrada
    @NotBlank(message = "El nombre es requerido")
    @Schema(description = "Nombre", example = "Laptop")
    private String nombre;
    
    @NotNull(message = "El precio es requerido")
    @Positive(message = "El precio debe ser > 0")
    @Schema(description = "Precio", example = "999.99")
    private BigDecimal precio;
    
    // Documentación completa
    @Schema(description = "Fecha de creación")
    private LocalDateTime fechaCreacion;
}
```

---

## 🔄 Transacciones

```java
@Service
@Transactional  // Por defecto, readOnly=false
public class ProductoService {
    
    // Método que modifica datos - necesita transacción
    @Override
    public ProductoDTO crear(ProductoDTO productoDTO) {
        // Transacción ACID automática
        // Si hay error, rollback automático
        return guardar(convertir(productoDTO));
    }
    
    // Método solo lectura - optimizar
    @Override
    @Transactional(readOnly = true)
    public List<ProductoDTO> obtenerTodos() {
        // No necesita actualizar, es más eficiente
        return repository.findAll();
    }
}
```

---

## 🧪 Testing

### Test de Servicio

```java
@SpringBootTest
class ProductoServiceTest {
    
    @Mock
    private ProductoRepository repository;
    
    @InjectMocks
    private ProductoService service;
    
    @Test
    void testCrearProducto() {
        // Arrange
        ProductoDTO dto = ProductoDTO.builder()
                .nombre("Test")
                .precio(BigDecimal.valueOf(99.99))
                .stock(10)
                .build();
        
        // Act
        ProductoDTO resultado = service.crear(dto);
        
        // Assert
        assertNotNull(resultado.getId());
        assertEquals("Test", resultado.getNombre());
    }
}
```

---

## 📋 DTO vs Entity

### ¿Cuándo usar Entity?

```java
// Entity - Mapeo directo a BD, usado internamente
@Entity
@Table(name = "productos")
public class Producto {
    @Id
    @GeneratedValue
    private Long id;
    
    // Campos exactos de BD
    private String nombre;
    private BigDecimal precio;
}
```

### ¿Cuándo usar DTO?

```java
// DTO - Transferencia entre capas, API
@Data
public class ProductoDTO {
    // Puede incluir campos calculados
    // Validaciones de entrada
    // Documentación Swagger
    
    @NotBlank
    @Schema(example = "Laptop")
    private String nombre;
}
```

### Conversión

```java
// Siempre convertir Entity → DTO antes de retornar
private ProductoDTO convertirADTO(Producto producto) {
    return ProductoDTO.builder()
            .id(producto.getId())
            .nombre(producto.getNombre())
            // ... otros campos
            .build();
}
```

---

## 🔐 Seguridad

### Validar Entrada

```java
// Siempre validar parámetros
if (id == null || id <= 0) {
    throw new ProductoValidacionException("ID inválido");
}

// Limpiar strings
String nombre = productoDTO.getNombre().trim();
```

### SQL Injection Prevention

```java
// ✅ CORRECTO - JPA/Hibernate previene SQL injection
@Query("SELECT p FROM Producto p WHERE p.nombre = :nombre")
List<Producto> findByNombre(@Param("nombre") String nombre);

// ❌ INCORRECTO - Vulnerable a SQL injection
List<Producto> findByQuery(String nombre) {
    entityManager.createQuery("SELECT p FROM Producto p WHERE p.nombre = '" + nombre + "'");
}
```

---

## 📈 Performance

### Índices en BD

```sql
-- El archivo init-db.sql incluye índices para optimizar consultas
CREATE INDEX idx_productos_nombre ON productos(LOWER(nombre));
CREATE INDEX idx_productos_precio ON productos(precio);
CREATE INDEX idx_productos_stock ON productos(stock);
```

### Lazy Loading vs Eager Loading

```java
// En Repository, ser explicit
@Query("SELECT p FROM Producto p LEFT JOIN FETCH p.items")
List<Producto> findAllWithItems();
```

### Paginación (para futuros requerimientos)

```java
// Spring Data JPA soporta paginación nativa
public interface ProductoRepository extends JpaRepository<Producto, Long>, 
        PagingAndSortingRepository<Producto, Long> {
}

// En Controller
@GetMapping
public ResponseEntity<Page<ProductoDTO>> obtenerTodos(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {
    
    Page<Producto> resultado = repository.findAll(
        PageRequest.of(page, size, Sort.by("id").descending())
    );
    
    return ResponseEntity.ok(resultado.map(this::convertirADTO));
}
```

---

## 🚀 Buenas Prácticas

### ✅ DO's (Hacer)

- ✅ Usar inyección de dependencias
- ✅ Validar entrada en cada capa
- ✅ Usar transacciones apropiadamente
- ✅ Loguear operaciones importantes
- ✅ Documentar con Swagger
- ✅ Usar nombres descriptivos
- ✅ Mantener métodos pequeños y enfocados
- ✅ Usar excepciones personalizadas
- ✅ Implementar principios SOLID

### ❌ DON'Ts (No Hacer)

- ❌ Mezclar lógica en el controlador
- ❌ Usar consultas SQL raw strings
- ❌ Ignorar excepciones
- ❌ No validar entrada del usuario
- ❌ Usar null checks excesivos
- ❌ Crear clases gigantes
- ❌ No documentar código complejo
- ❌ Modificar estado global
- ❌ Ignorar logs de error

---

## 📚 Recursos Útiles

- [Spring Boot Best Practices](https://spring.io/blog/)
- [Clean Code by Robert C. Martin](https://www.oreilly.com/library/view/clean-code-a/9780136083238/)
- [Effective Java by Joshua Bloch](https://www.oreilly.com/library/view/effective-java-3rd/9780134685991/)
- [RESTful Best Practices](https://restfulapi.net/best-practices/)

---

**Última actualización**: Enero 2024

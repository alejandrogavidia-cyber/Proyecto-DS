# 🚀 Guía de Extensión - Cómo Agregar Nuevas Características

## 📝 Tabla de Contenidos

1. [Agregar Nueva Entidad](#agregar-nueva-entidad)
2. [Agregar Nuevo Endpoint](#agregar-nuevo-endpoint)
3. [Agregar Validaciones](#agregar-validaciones)
4. [Agregar Búsquedas Personalizadas](#agregar-búsquedas-personalizadas)
5. [Agregar Relaciones](#agregar-relaciones)

---

## 🏗️ Agregar Nueva Entidad

### Ejemplo: Agregar Tabla de Categorías

#### Paso 1: Crear la Entidad

```java
// src/main/java/com/utec/productos/entity/Categoria.java
package com.utec.productos.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "categorias")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @PrePersist
    protected void onCreate() {
        this.fechaCreacion = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }
}
```

#### Paso 2: Crear el DTO

```java
// src/main/java/com/utec/productos/dto/CategoriaDTO.java
package com.utec.productos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Modelo de Categoría")
public class CategoriaDTO {

    @Schema(description = "ID de la categoría")
    private Long id;

    @NotBlank(message = "El nombre de la categoría es requerido")
    @Schema(description = "Nombre", example = "Electrónica")
    private String nombre;

    @NotBlank(message = "La descripción es requerida")
    @Schema(description = "Descripción")
    private String descripcion;

    @Schema(description = "Fecha de creación")
    private LocalDateTime fechaCreacion;

    @Schema(description = "Fecha de actualización")
    private LocalDateTime fechaActualizacion;
}
```

#### Paso 3: Crear el Repository

```java
// src/main/java/com/utec/productos/repository/CategoriaRepository.java
package com.utec.productos.repository;

import com.utec.productos.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    
    List<Categoria> findByNombreIgnoreCaseContaining(String nombre);
    
    boolean existsByNombreIgnoreCase(String nombre);
}
```

#### Paso 4: Crear Interfaz de Servicio

```java
// src/main/java/com/utec/productos/service/ICategoriaService.java
package com.utec.productos.service;

import com.utec.productos.dto.CategoriaDTO;
import java.util.List;

public interface ICategoriaService {
    
    List<CategoriaDTO> obtenerTodas();
    
    CategoriaDTO obtenerPorId(Long id);
    
    CategoriaDTO crear(CategoriaDTO categoriaDTO);
    
    CategoriaDTO actualizar(Long id, CategoriaDTO categoriaDTO);
    
    void eliminar(Long id);
    
    List<CategoriaDTO> buscarPorNombre(String nombre);
}
```

#### Paso 5: Crear Implementación del Servicio

```java
// src/main/java/com/utec/productos/service/CategoriaService.java
package com.utec.productos.service;

import com.utec.productos.dto.CategoriaDTO;
import com.utec.productos.entity.Categoria;
import com.utec.productos.exception.ProductoNoEncontradoException;
import com.utec.productos.exception.ProductoValidacionException;
import com.utec.productos.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class CategoriaService implements ICategoriaService {

    private final CategoriaRepository categoriaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaDTO> obtenerTodas() {
        log.info("Obteniendo todas las categorías");
        return categoriaRepository.findAll()
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoriaDTO obtenerPorId(Long id) {
        log.info("Obteniendo categoría con ID: {}", id);
        validarId(id);
        return categoriaRepository.findById(id)
                .map(this::convertirADTO)
                .orElseThrow(() -> new ProductoNoEncontradoException("Categoría con ID " + id + " no encontrada"));
    }

    @Override
    public CategoriaDTO crear(CategoriaDTO categoriaDTO) {
        log.info("Creando nueva categoría: {}", categoriaDTO.getNombre());
        validarCategoriaDTO(categoriaDTO);
        validarDuplicado(categoriaDTO.getNombre());

        Categoria categoria = Categoria.builder()
                .nombre(categoriaDTO.getNombre().trim())
                .descripcion(categoriaDTO.getDescripcion().trim())
                .build();

        Categoria categoriaSaved = categoriaRepository.save(categoria);
        log.info("Categoría creada con ID: {}", categoriaSaved.getId());
        return convertirADTO(categoriaSaved);
    }

    @Override
    public CategoriaDTO actualizar(Long id, CategoriaDTO categoriaDTO) {
        log.info("Actualizando categoría con ID: {}", id);
        validarId(id);
        validarCategoriaDTO(categoriaDTO);

        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ProductoNoEncontradoException("Categoría con ID " + id + " no encontrada"));

        if (!categoria.getNombre().equalsIgnoreCase(categoriaDTO.getNombre())) {
            validarDuplicado(categoriaDTO.getNombre());
        }

        categoria.setNombre(categoriaDTO.getNombre().trim());
        categoria.setDescripcion(categoriaDTO.getDescripcion().trim());

        Categoria actualizada = categoriaRepository.save(categoria);
        return convertirADTO(actualizada);
    }

    @Override
    public void eliminar(Long id) {
        log.info("Eliminando categoría con ID: {}", id);
        validarId(id);
        
        if (!categoriaRepository.existsById(id)) {
            throw new ProductoNoEncontradoException("Categoría con ID " + id + " no encontrada");
        }
        
        categoriaRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaDTO> buscarPorNombre(String nombre) {
        log.info("Buscando categorías por nombre: {}", nombre);
        return categoriaRepository.findByNombreIgnoreCaseContaining(nombre)
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new ProductoValidacionException("El ID debe ser mayor a 0");
        }
    }

    private void validarCategoriaDTO(CategoriaDTO categoriaDTO) {
        if (categoriaDTO == null) {
            throw new ProductoValidacionException("La categoría no puede ser nula");
        }
        if (categoriaDTO.getNombre() == null || categoriaDTO.getNombre().trim().isEmpty()) {
            throw new ProductoValidacionException("El nombre de la categoría es obligatorio");
        }
        if (categoriaDTO.getDescripcion() == null || categoriaDTO.getDescripcion().trim().isEmpty()) {
            throw new ProductoValidacionException("La descripción de la categoría es obligatoria");
        }
    }

    private void validarDuplicado(String nombre) {
        if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ProductoValidacionException("Ya existe una categoría con el nombre: " + nombre);
        }
    }

    private CategoriaDTO convertirADTO(Categoria categoria) {
        return CategoriaDTO.builder()
                .id(categoria.getId())
                .nombre(categoria.getNombre())
                .descripcion(categoria.getDescripcion())
                .fechaCreacion(categoria.getFechaCreacion())
                .fechaActualizacion(categoria.getFechaActualizacion())
                .build();
    }
}
```

#### Paso 6: Crear el Controller

```java
// src/main/java/com/utec/productos/controller/CategoriaController.java
package com.utec.productos.controller;

import com.utec.productos.dto.CategoriaDTO;
import com.utec.productos.service.ICategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Categorías", description = "API CRUD de Categorías")
public class CategoriaController {

    private final ICategoriaService categoriaService;

    @GetMapping
    @Operation(summary = "Obtener todas las categorías")
    @ApiResponse(responseCode = "200", description = "Lista de categorías")
    public ResponseEntity<List<CategoriaDTO>> obtenerTodas() {
        log.info("GET /api/v1/categorias");
        return ResponseEntity.ok(categoriaService.obtenerTodas());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener categoría por ID")
    public ResponseEntity<CategoriaDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(categoriaService.obtenerPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear nueva categoría")
    public ResponseEntity<CategoriaDTO> crear(@Valid @RequestBody CategoriaDTO categoriaDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.crear(categoriaDTO));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar categoría")
    public ResponseEntity<CategoriaDTO> actualizar(@PathVariable Long id, 
                                                   @Valid @RequestBody CategoriaDTO categoriaDTO) {
        return ResponseEntity.ok(categoriaService.actualizar(id, categoriaDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar categoría")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        categoriaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/buscar/nombre")
    @Operation(summary = "Buscar categorías por nombre")
    public ResponseEntity<List<CategoriaDTO>> buscarPorNombre(@RequestParam String nombre) {
        return ResponseEntity.ok(categoriaService.buscarPorNombre(nombre));
    }
}
```

---

## 🔗 Agregar Relaciones

### Ejemplo: Relacionar Producto con Categoría

#### Paso 1: Agregar Relación en Producto

```java
@Entity
@Table(name = "productos")
public class Producto {
    // ... campos existentes ...

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;
}
```

#### Paso 2: Agregar SQL Migration

```sql
ALTER TABLE productos ADD COLUMN categoria_id BIGINT NOT NULL DEFAULT 1;
ALTER TABLE productos ADD CONSTRAINT fk_productos_categoria 
    FOREIGN KEY (categoria_id) REFERENCES categorias(id);
ALTER TABLE productos ALTER COLUMN categoria_id DROP DEFAULT;
```

#### Paso 3: Actualizar DTO

```java
@Data
public class ProductoDTO {
    // ... campos existentes ...
    
    @Schema(description = "ID de la categoría")
    private Long categoriaId;
}
```

---

## 🎨 Agregar Validaciones Personalizadas

### Ejemplo: Validador Personalizado

```java
// src/main/java/com/utec/productos/validator/PrecioValido.java
package com.utec.productos.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PrecioValidator.class)
@Documented
public @interface PrecioValido {
    String message() default "El precio no es válido";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
```

```java
// src/main/java/com/utec/productos/validator/PrecioValidator.java
package com.utec.productos.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.math.BigDecimal;

public class PrecioValidator implements ConstraintValidator<PrecioValido, BigDecimal> {
    
    @Override
    public void initialize(PrecioValido annotation) {
    }
    
    @Override
    public boolean isValid(BigDecimal value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        
        // Precio no puede tener más de 2 decimales
        return value.scale() <= 2 && value.compareTo(BigDecimal.ZERO) > 0;
    }
}
```

```java
// Uso en DTO
@Data
public class ProductoDTO {
    @PrecioValido
    private BigDecimal precio;
}
```

---

## 🔍 Agregar Búsquedas Personalizadas

### Ejemplo: Búsqueda Avanzada

```java
// src/main/java/com/utec/productos/repository/ProductoRepository.java
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    
    // Búsqueda avanzada con especificaciones
    @Query("""
        SELECT p FROM Producto p 
        WHERE (:nombre IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))
        AND (:precioMin IS NULL OR p.precio >= :precioMin)
        AND (:precioMax IS NULL OR p.precio <= :precioMax)
        AND (:stock IS NULL OR p.stock >= :stock)
        ORDER BY p.nombre ASC
    """)
    List<Producto> buscarAvanzado(
        @Param("nombre") String nombre,
        @Param("precioMin") BigDecimal precioMin,
        @Param("precioMax") BigDecimal precioMax,
        @Param("stock") Integer stock
    );
}
```

```java
// En ProductoService
public List<ProductoDTO> buscarAvanzado(String nombre, BigDecimal precioMin, 
                                        BigDecimal precioMax, Integer stock) {
    return productoRepository.buscarAvanzado(nombre, precioMin, precioMax, stock)
            .stream()
            .map(this::convertirADTO)
            .toList();
}
```

```java
// En ProductoController
@GetMapping("/buscar/avanzado")
public ResponseEntity<List<ProductoDTO>> buscarAvanzado(
        @RequestParam(required = false) String nombre,
        @RequestParam(required = false) BigDecimal precioMin,
        @RequestParam(required = false) BigDecimal precioMax,
        @RequestParam(required = false) Integer stock) {
    
    return ResponseEntity.ok(productoService.buscarAvanzado(nombre, precioMin, precioMax, stock));
}
```

---

## 🔐 Agregar Seguridad

### Agregar Spring Security

```xml
<!-- Agregar a pom.xml -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt</artifactId>
    <version>0.12.3</version>
</dependency>
```

```java
// src/main/java/com/utec/productos/config/SecurityConfig.java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/swagger-ui.html", "/v3/api-docs/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/productos").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/v1/productos").permitAll()
                .anyRequest().authenticated()
            );
        
        return http.build();
    }
}
```

---

## 📊 Agregar Paginación

```java
// En Repository
public interface ProductoRepository extends JpaRepository<Producto, Long>, 
        PagingAndSortingRepository<Producto, Long> {
}

// En Controller
@GetMapping
public ResponseEntity<Page<ProductoDTO>> obtenerTodos(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "id,desc") String sort) {
    
    Sort sortOrder = Sort.by("id").descending();
    PageRequest pageRequest = PageRequest.of(page, size, sortOrder);
    
    return ResponseEntity.ok(
        productoService.obtenerTodos(pageRequest)
            .map(this::convertirADTO)
    );
}
```

---

## 📈 Agregar Auditoría

```java
// src/main/java/com/utec/productos/entity/AuditEntity.java
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public class AuditEntity {
    
    @CreatedBy
    private String createdBy;
    
    @CreatedDate
    private LocalDateTime createdDate;
    
    @LastModifiedBy
    private String lastModifiedBy;
    
    @LastModifiedDate
    private LocalDateTime lastModifiedDate;
}

// Hacer que Producto extienda AuditEntity
@Entity
public class Producto extends AuditEntity {
    // ...
}
```

---

**¡Con esta guía puedes extender la aplicación con nuevas características!** 🚀

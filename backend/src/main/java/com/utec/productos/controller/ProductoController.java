package com.utec.productos.controller;

import com.utec.productos.dto.ProductoDTO;
import com.utec.productos.service.IProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador REST para la gestión de Productos.
 * Expone los endpoints de la API CRUD.
 * Arquitectura MVC - Capa de Presentación (Controllers)
 * Principios SOLID aplicados:
 * - Single Responsibility: Responsable solo de manejar solicitudes HTTP
 * - Open/Closed: Abierta para extensión
 */
@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Productos", description = "API CRUD de Productos")
public class ProductoController {

    private final IProductoService productoService;

    /**
     * Obtiene todos los productos
     * GET /api/v1/productos
     */
    @GetMapping
    @Operation(summary = "Obtener todos los productos", description = "Retorna una lista de todos los productos")
    @ApiResponse(responseCode = "200", description = "Lista de productos obtenida exitosamente",
            content = @Content(schema = @Schema(implementation = ProductoDTO.class)))
    public ResponseEntity<List<ProductoDTO>> obtenerTodos() {
        log.info("GET /api/v1/productos - Obteniendo todos los productos");
        List<ProductoDTO> productos = productoService.obtenerTodos();
        return ResponseEntity.ok(productos);
    }

    /**
     * Obtiene un producto por ID
     * GET /api/v1/productos/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por ID", description = "Retorna un producto específico por su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto encontrado",
                    content = @Content(schema = @Schema(implementation = ProductoDTO.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
            @ApiResponse(responseCode = "400", description = "ID inválido")
    })
    public ResponseEntity<ProductoDTO> obtenerPorId(
            @PathVariable
            @Parameter(description = "ID del producto", example = "1")
            Long id) {
        log.info("GET /api/v1/productos/{} - Obteniendo producto por ID", id);
        ProductoDTO producto = productoService.obtenerPorId(id);
        return ResponseEntity.ok(producto);
    }

    /**
     * Crea un nuevo producto
     * POST /api/v1/productos
     */
    @PostMapping
    @Operation(summary = "Crear nuevo producto", description = "Crea un nuevo producto con los datos proporcionados")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Producto creado exitosamente",
                    content = @Content(schema = @Schema(implementation = ProductoDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o producto duplicado"),
            @ApiResponse(responseCode = "422", description = "Error de validación")
    })
    public ResponseEntity<ProductoDTO> crear(
            @Valid @RequestBody
            @Parameter(description = "Datos del producto a crear")
            ProductoDTO productoDTO) {
        log.info("POST /api/v1/productos - Creando nuevo producto: {}", productoDTO.getNombre());
        ProductoDTO productoCreado = productoService.crear(productoDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(productoCreado);
    }

    /**
     * Actualiza un producto existente
     * PUT /api/v1/productos/{id}
     */
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto", description = "Actualiza un producto existente con los nuevos datos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto actualizado exitosamente",
                    content = @Content(schema = @Schema(implementation = ProductoDTO.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "422", description = "Error de validación")
    })
    public ResponseEntity<ProductoDTO> actualizar(
            @PathVariable
            @Parameter(description = "ID del producto a actualizar", example = "1")
            Long id,
            @Valid @RequestBody
            @Parameter(description = "Nuevos datos del producto")
            ProductoDTO productoDTO) {
        log.info("PUT /api/v1/productos/{} - Actualizando producto", id);
        ProductoDTO productoActualizado = productoService.actualizar(id, productoDTO);
        return ResponseEntity.ok(productoActualizado);
    }

    /**
     * Elimina un producto
     * DELETE /api/v1/productos/{id}
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto", description = "Elimina un producto específico por su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Producto eliminado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
            @ApiResponse(responseCode = "400", description = "ID inválido")
    })
    public ResponseEntity<Void> eliminar(
            @PathVariable
            @Parameter(description = "ID del producto a eliminar", example = "1")
            Long id) {
        log.info("DELETE /api/v1/productos/{} - Eliminando producto", id);
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // ============ Endpoints de Búsqueda y Filtros ============

    /**
     * Busca productos por nombre
     * GET /api/v1/productos/buscar/nombre?nombre=texto
     */
    @GetMapping("/buscar/nombre")
    @Operation(summary = "Buscar productos por nombre", description = "Busca productos cuyo nombre contiene el texto especificado (insensible a mayúsculas)")
    @ApiResponse(responseCode = "200", description = "Búsqueda realizada exitosamente",
            content = @Content(schema = @Schema(implementation = ProductoDTO.class)))
    public ResponseEntity<List<ProductoDTO>> buscarPorNombre(
            @RequestParam
            @Parameter(description = "Texto de búsqueda", example = "laptop")
            String nombre) {
        log.info("GET /api/v1/productos/buscar/nombre - Buscando productos por nombre: {}", nombre);
        List<ProductoDTO> productos = productoService.buscarPorNombre(nombre);
        return ResponseEntity.ok(productos);
    }

    /**
     * Busca productos por rango de precio
     * GET /api/v1/productos/buscar/precio?precioMin=100&precioMax=1000
     */
    @GetMapping("/buscar/precio")
    @Operation(summary = "Buscar productos por rango de precio", description = "Busca productos cuyo precio está dentro del rango especificado")
    @ApiResponse(responseCode = "200", description = "Búsqueda realizada exitosamente",
            content = @Content(schema = @Schema(implementation = ProductoDTO.class)))
    public ResponseEntity<List<ProductoDTO>> buscarPorPrecio(
            @RequestParam
            @Parameter(description = "Precio mínimo", example = "100.00")
            BigDecimal precioMin,
            @RequestParam
            @Parameter(description = "Precio máximo", example = "1000.00")
            BigDecimal precioMax) {
        log.info("GET /api/v1/productos/buscar/precio - Buscando productos por rango: {} - {}", precioMin, precioMax);
        List<ProductoDTO> productos = productoService.buscarPorPrecio(precioMin, precioMax);
        return ResponseEntity.ok(productos);
    }

    /**
     * Obtiene productos con stock disponible
     * GET /api/v1/productos/stock/disponible
     */
    @GetMapping("/stock/disponible")
    @Operation(summary = "Obtener productos con stock disponible", description = "Retorna productos que tienen stock mayor a 0")
    @ApiResponse(responseCode = "200", description = "Lista de productos con stock",
            content = @Content(schema = @Schema(implementation = ProductoDTO.class)))
    public ResponseEntity<List<ProductoDTO>> obtenerProductosConStock() {
        log.info("GET /api/v1/productos/stock/disponible - Obteniendo productos con stock");
        List<ProductoDTO> productos = productoService.obtenerProductosConStock();
        return ResponseEntity.ok(productos);
    }

    /**
     * Obtiene productos con bajo stock
     * GET /api/v1/productos/stock/bajo?umbral=10
     */
    @GetMapping("/stock/bajo")
    @Operation(summary = "Obtener productos con bajo stock", description = "Retorna productos con stock menor o igual al umbral especificado")
    @ApiResponse(responseCode = "200", description = "Lista de productos con bajo stock",
            content = @Content(schema = @Schema(implementation = ProductoDTO.class)))
    public ResponseEntity<List<ProductoDTO>> obtenerProductosBajoStock(
            @RequestParam
            @Parameter(description = "Umbral de stock considerado bajo", example = "10")
            Integer umbral) {
        log.info("GET /api/v1/productos/stock/bajo - Obteniendo productos con stock bajo (umbral: {})", umbral);
        List<ProductoDTO> productos = productoService.obtenerProductosBajoStock(umbral);
        return ResponseEntity.ok(productos);
    }

    /**
     * Obtiene estadísticas de productos
     * GET /api/v1/productos/estadisticas
     */
    @GetMapping("/estadisticas")
    @Operation(summary = "Obtener estadísticas de productos", description = "Retorna estadísticas generales de los productos en la base de datos")
    @ApiResponse(responseCode = "200", description = "Estadísticas obtenidas exitosamente")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas() {
        log.info("GET /api/v1/productos/estadisticas - Obteniendo estadísticas");
        List<ProductoDTO> todos = productoService.obtenerTodos();
        List<ProductoDTO> conStock = productoService.obtenerProductosConStock();

        Map<String, Object> estadisticas = new HashMap<>();
        estadisticas.put("totalProductos", todos.size());
        estadisticas.put("productosConStock", conStock.size());
        estadisticas.put("productosAgotados", todos.size() - conStock.size());

        if (!todos.isEmpty()) {
            BigDecimal precioPromedio = todos.stream()
                    .map(ProductoDTO::getPrecio)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(todos.size()), 2, java.math.RoundingMode.HALF_UP);

            BigDecimal precioMax = todos.stream()
                    .map(ProductoDTO::getPrecio)
                    .max(BigDecimal::compareTo)
                    .orElse(BigDecimal.ZERO);

            BigDecimal precioMin = todos.stream()
                    .map(ProductoDTO::getPrecio)
                    .min(BigDecimal::compareTo)
                    .orElse(BigDecimal.ZERO);

            Integer stockTotal = todos.stream()
                    .map(ProductoDTO::getStock)
                    .reduce(0, Integer::sum);

            estadisticas.put("precioPromedio", precioPromedio);
            estadisticas.put("precioMaximo", precioMax);
            estadisticas.put("precioMinimo", precioMin);
            estadisticas.put("stockTotal", stockTotal);
        }

        return ResponseEntity.ok(estadisticas);
    }
}

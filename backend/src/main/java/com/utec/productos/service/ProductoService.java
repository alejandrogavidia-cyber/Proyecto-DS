package com.utec.productos.service;

import com.utec.productos.dto.ProductoDTO;
import com.utec.productos.entity.Producto;
import com.utec.productos.exception.ProductoNoEncontradoException;
import com.utec.productos.exception.ProductoValidacionException;
import com.utec.productos.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Implementación del servicio de Producto.
 * Contiene la lógica de negocio.
 * Principios SOLID aplicados:
 * - Single Responsibility: Responsable solo de la lógica de negocio de productos
 * - Open/Closed: Abierta para extensión
 * - Liskov Substitution: Implementa correctamente la interfaz
 * - Interface Segregation: Implementa una interfaz bien definida
 * - Dependency Inversion: Depende de ProductoRepository (abstracción)
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ProductoService implements IProductoService {

    private final ProductoRepository productoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ProductoDTO> obtenerTodos() {
        log.info("Obteniendo todos los productos");
        return productoRepository.findAll()
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoDTO obtenerPorId(Long id) {
        log.info("Obteniendo producto con ID: {}", id);
        validarId(id);
        return productoRepository.findById(id)
                .map(this::convertirADTO)
                .orElseThrow(() -> {
                    log.warn("Producto no encontrado con ID: {}", id);
                    return new ProductoNoEncontradoException(id);
                });
    }

    @Override
    public ProductoDTO crear(ProductoDTO productoDTO) {
        log.info("Creando nuevo producto: {}", productoDTO.getNombre());
        validarProductoDTO(productoDTO);
        validarDuplicado(productoDTO.getNombre());

        Producto producto = Producto.builder()
                .nombre(productoDTO.getNombre().trim())
                .descripcion(productoDTO.getDescripcion().trim())
                .precio(productoDTO.getPrecio())
                .stock(productoDTO.getStock())
                .build();

        Producto productoGuardado = productoRepository.save(producto);
        log.info("Producto creado exitosamente con ID: {}", productoGuardado.getId());
        return convertirADTO(productoGuardado);
    }

    @Override
    public ProductoDTO actualizar(Long id, ProductoDTO productoDTO) {
        log.info("Actualizando producto con ID: {}", id);
        validarId(id);
        validarProductoDTO(productoDTO);

        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Producto no encontrado para actualizar con ID: {}", id);
                    return new ProductoNoEncontradoException(id);
                });

        // Validar duplicado solo si el nombre cambió
        if (!producto.getNombre().equalsIgnoreCase(productoDTO.getNombre())) {
            validarDuplicado(productoDTO.getNombre());
        }

        producto.setNombre(productoDTO.getNombre().trim());
        producto.setDescripcion(productoDTO.getDescripcion().trim());
        producto.setPrecio(productoDTO.getPrecio());
        producto.setStock(productoDTO.getStock());

        Producto productoActualizado = productoRepository.save(producto);
        log.info("Producto actualizado exitosamente con ID: {}", id);
        return convertirADTO(productoActualizado);
    }

    @Override
    public void eliminar(Long id) {
        log.info("Eliminando producto con ID: {}", id);
        validarId(id);

        if (!productoRepository.existsById(id)) {
            log.warn("Producto no encontrado para eliminar con ID: {}", id);
            throw new ProductoNoEncontradoException(id);
        }

        productoRepository.deleteById(id);
        log.info("Producto eliminado exitosamente con ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoDTO> buscarPorNombre(String nombre) {
        log.info("Buscando productos por nombre: {}", nombre);
        validarParametroBusqueda(nombre);
        return productoRepository.findByNombreIgnoreCaseContaining(nombre)
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoDTO> buscarPorPrecio(BigDecimal precioMin, BigDecimal precioMax) {
        log.info("Buscando productos por rango de precio: {} - {}", precioMin, precioMax);
        validarRangoPrecio(precioMin, precioMax);
        return productoRepository.findByPrecioRange(precioMin, precioMax)
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoDTO> obtenerProductosConStock() {
        log.info("Obteniendo productos con stock disponible");
        return productoRepository.findProductosConStock()
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoDTO> obtenerProductosBajoStock(Integer umbral) {
        log.info("Obteniendo productos con stock bajo (umbral: {})", umbral);
        validarUmbral(umbral);
        return productoRepository.findProductosBajoStock(umbral)
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    // ============ Métodos privados de validación ============

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new ProductoValidacionException("El ID debe ser mayor a 0");
        }
    }

    private void validarProductoDTO(ProductoDTO productoDTO) {
        if (productoDTO == null) {
            throw new ProductoValidacionException("El producto no puede ser nulo");
        }

        if (productoDTO.getNombre() == null || productoDTO.getNombre().trim().isEmpty()) {
            throw new ProductoValidacionException("El nombre del producto es obligatorio");
        }

        if (productoDTO.getDescripcion() == null || productoDTO.getDescripcion().trim().isEmpty()) {
            throw new ProductoValidacionException("La descripción del producto es obligatoria");
        }

        if (productoDTO.getPrecio() == null || productoDTO.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ProductoValidacionException("El precio debe ser mayor a 0");
        }

        if (productoDTO.getStock() == null || productoDTO.getStock() < 0) {
            throw new ProductoValidacionException("El stock no puede ser negativo");
        }
    }

    private void validarDuplicado(String nombre) {
        if (productoRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ProductoValidacionException("Ya existe un producto con el nombre: " + nombre);
        }
    }

    private void validarParametroBusqueda(String parametro) {
        if (parametro == null || parametro.trim().isEmpty()) {
            throw new ProductoValidacionException("El parámetro de búsqueda no puede estar vacío");
        }
    }

    private void validarRangoPrecio(BigDecimal precioMin, BigDecimal precioMax) {
        if (precioMin == null || precioMax == null) {
            throw new ProductoValidacionException("Los precios mínimo y máximo son obligatorios");
        }

        if (precioMin.compareTo(BigDecimal.ZERO) < 0 || precioMax.compareTo(BigDecimal.ZERO) < 0) {
            throw new ProductoValidacionException("Los precios no pueden ser negativos");
        }

        if (precioMin.compareTo(precioMax) > 0) {
            throw new ProductoValidacionException("El precio mínimo no puede ser mayor al máximo");
        }
    }

    private void validarUmbral(Integer umbral) {
        if (umbral == null || umbral < 0) {
            throw new ProductoValidacionException("El umbral de stock debe ser mayor o igual a 0");
        }
    }

    // ============ Método privado de conversión ============

    private ProductoDTO convertirADTO(Producto producto) {
        return ProductoDTO.builder()
                .id(producto.getId())
                .nombre(producto.getNombre())
                .descripcion(producto.getDescripcion())
                .precio(producto.getPrecio())
                .stock(producto.getStock())
                .fechaCreacion(producto.getFechaCreacion())
                .fechaActualizacion(producto.getFechaActualizacion())
                .build();
    }
}

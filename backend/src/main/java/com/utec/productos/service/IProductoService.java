package com.utec.productos.service;

import com.utec.productos.dto.ProductoDTO;

import java.math.BigDecimal;
import java.util.List;

/**
 * Interfaz de servicio para Producto.
 * Define los contratos que debe cumplir el servicio.
 * Principios SOLID aplicados:
 * - Interface Segregation: Interfaz específica y cohesiva
 * - Open/Closed: Abierta para extensión mediante implementaciones
 * - Dependency Inversion: Depende de abstracciones, no de implementaciones
 */
public interface IProductoService {

    /**
     * Obtiene todos los productos
     *
     * @return Lista de todos los productos
     */
    List<ProductoDTO> obtenerTodos();

    /**
     * Obtiene un producto por ID
     *
     * @param id ID del producto
     * @return ProductoDTO del producto encontrado
     * @throws com.utec.productos.exception.ProductoNoEncontradoException si no existe
     */
    ProductoDTO obtenerPorId(Long id);

    /**
     * Crea un nuevo producto
     *
     * @param productoDTO Datos del producto a crear
     * @return ProductoDTO del producto creado
     * @throws com.utec.productos.exception.ProductoValidacionException si hay validación fallida
     */
    ProductoDTO crear(ProductoDTO productoDTO);

    /**
     * Actualiza un producto existente
     *
     * @param id ID del producto a actualizar
     * @param productoDTO Nuevos datos del producto
     * @return ProductoDTO del producto actualizado
     * @throws com.utec.productos.exception.ProductoNoEncontradoException si no existe
     */
    ProductoDTO actualizar(Long id, ProductoDTO productoDTO);

    /**
     * Elimina un producto
     *
     * @param id ID del producto a eliminar
     * @throws com.utec.productos.exception.ProductoNoEncontradoException si no existe
     */
    void eliminar(Long id);

    /**
     * Busca productos por nombre
     *
     * @param nombre Nombre o parte del nombre del producto
     * @return Lista de productos que coinciden
     */
    List<ProductoDTO> buscarPorNombre(String nombre);

    /**
     * Busca productos por rango de precio
     *
     * @param precioMin Precio mínimo
     * @param precioMax Precio máximo
     * @return Lista de productos en el rango
     */
    List<ProductoDTO> buscarPorPrecio(BigDecimal precioMin, BigDecimal precioMax);

    /**
     * Obtiene productos con stock disponible
     *
     * @return Lista de productos con stock > 0
     */
    List<ProductoDTO> obtenerProductosConStock();

    /**
     * Obtiene productos con bajo stock
     *
     * @param umbral Cantidad considerada como bajo stock
     * @return Lista de productos con stock <= umbral
     */
    List<ProductoDTO> obtenerProductosBajoStock(Integer umbral);
}

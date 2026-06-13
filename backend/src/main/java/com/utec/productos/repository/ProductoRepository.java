package com.utec.productos.repository;

import com.utec.productos.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad Producto.
 * Extiende JpaRepository para operaciones CRUD automáticas.
 * Principios SOLID aplicados:
 * - Dependency Inversion: Define abstracciones para acceso a datos
 * - Single Responsibility: Responsable solo de operaciones de persistencia
 */
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    /**
     * Busca productos por nombre (búsqueda parcial, insensible a mayúsculas)
     *
     * @param nombre Nombre parcial o completo del producto
     * @return Lista de productos que coinciden con el nombre
     */
    List<Producto> findByNombreIgnoreCaseContaining(String nombre);

    /**
     * Verifica si existe un producto con un nombre específico
     *
     * @param nombre Nombre del producto
     * @return true si existe, false si no existe
     */
    boolean existsByNombreIgnoreCase(String nombre);

    /**
     * Busca productos por rango de precio
     *
     * @param precioMin Precio mínimo
     * @param precioMax Precio máximo
     * @return Lista de productos dentro del rango
     */
    @Query("SELECT p FROM Producto p WHERE p.precio BETWEEN :precioMin AND :precioMax ORDER BY p.precio ASC")
    List<Producto> findByPrecioRange(@Param("precioMin") java.math.BigDecimal precioMin,
                                     @Param("precioMax") java.math.BigDecimal precioMax);

    /**
     * Busca productos con stock disponible
     *
     * @return Lista de productos con stock mayor a 0
     */
    @Query("SELECT p FROM Producto p WHERE p.stock > 0 ORDER BY p.stock DESC")
    List<Producto> findProductosConStock();

    /**
     * Busca productos con bajo stock
     *
     * @param umbral Cantidad de stock considerada como baja
     * @return Lista de productos con stock igual o menor al umbral
     */
    @Query("SELECT p FROM Producto p WHERE p.stock <= :umbral ORDER BY p.stock ASC")
    List<Producto> findProductosBajoStock(@Param("umbral") Integer umbral);
}

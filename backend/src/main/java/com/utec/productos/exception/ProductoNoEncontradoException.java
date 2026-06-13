package com.utec.productos.exception;

/**
 * Excepción lanzada cuando no se encuentra un producto por ID.
 * Principios SOLID aplicados:
 * - Single Responsibility: Responsable solo de representar este tipo de error
 */
public class ProductoNoEncontradoException extends RuntimeException {

    public ProductoNoEncontradoException(Long id) {
        super("Producto con ID " + id + " no encontrado");
    }

    public ProductoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}

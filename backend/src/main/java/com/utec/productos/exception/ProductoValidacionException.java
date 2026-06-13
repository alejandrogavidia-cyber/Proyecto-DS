package com.utec.productos.exception;

/**
 * Excepción lanzada cuando hay un conflicto en la validación de datos.
 * Principios SOLID aplicados:
 * - Single Responsibility: Responsable solo de representar este tipo de error
 */
public class ProductoValidacionException extends RuntimeException {

    public ProductoValidacionException(String mensaje) {
        super(mensaje);
    }

    public ProductoValidacionException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}

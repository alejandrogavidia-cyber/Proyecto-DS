package com.utec.productos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO (Data Transfer Object) para la Entidad Producto.
 * Se utiliza para transferir datos entre capas y validar entrada.
 * Principios SOLID aplicados:
 * - Interface Segregation: DTO específico para esta entidad
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Modelo de Producto")
public class ProductoDTO {

    @Schema(description = "ID del producto", example = "1")
    private Long id;

    @NotBlank(message = "El nombre del producto es requerido")
    @Schema(description = "Nombre del producto", example = "Laptop Dell", required = true)
    private String nombre;

    @NotBlank(message = "La descripción del producto es requerida")
    @Schema(description = "Descripción del producto", example = "Laptop Dell Inspiron 15 con procesador Intel i7")
    private String descripcion;

    @NotNull(message = "El precio es requerido")
    @Positive(message = "El precio debe ser mayor a 0")
    @Schema(description = "Precio unitario del producto", example = "899.99", required = true)
    private BigDecimal precio;

    @NotNull(message = "El stock es requerido")
    @Min(value = 0, message = "El stock no puede ser negativo")
    @Schema(description = "Cantidad disponible en stock", example = "50", required = true)
    private Integer stock;

    @Schema(description = "Fecha de creación", example = "2024-01-15T10:30:00")
    private LocalDateTime fechaCreacion;

    @Schema(description = "Fecha de última actualización", example = "2024-01-15T10:30:00")
    private LocalDateTime fechaActualizacion;
}

package com.utec.productos;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal de la aplicación Spring Boot
 * Punto de entrada de la aplicación
 */
@SpringBootApplication
@OpenAPIDefinition(
    info = @Info(
        title = "Vertex Electronics - Productos API",
        version = "1.0.0",
        description = "API RESTful para gestión de componentes electrónicos - Vertex Electronics"
    )
)
public class ProductosApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductosApplication.class, args);
    }
}

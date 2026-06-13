package com.utec.productos.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de Swagger/OpenAPI 3.0
 * Define la documentación de la API
 */
@Configuration
public class OpenAPIConfig {

    @Value("${app.openapi.dev-url:http://localhost:8080}")
    private String devUrl;

    @Value("${app.openapi.prod-url:}")
    private String prodUrl;

    @Bean
    public OpenAPI myOpenAPI() {
        Server devServer = new Server();
        devServer.setUrl(devUrl);
        devServer.setDescription("Server URL in Development environment");

        Server prodServer = new Server();
        prodServer.setUrl(prodUrl);
        prodServer.setDescription("Server URL in Production environment");

        Contact contact = new Contact();
        contact.setEmail("soporte@vertexelectronics.com");
        contact.setName("Vertex Electronics - Soporte Técnico");
        contact.setUrl("https://www.vertexelectronics.com");

        License license = new License()
                .name("MIT License")
                .url("https://choosealicense.com/licenses/mit/");

        Info info = new Info()
                .title("Vertex Electronics - Productos API")
                .version("1.0.0")
                .contact(contact)
                .description("API RESTful para gestión de componentes electrónicos de Vertex Electronics. Permite realizar operaciones CRUD sobre el catálogo de productos.")
                .license(license);

        List<Server> servers = prodUrl != null && !prodUrl.isEmpty()
                ? List.of(devServer, prodServer)
                : List.of(devServer);

        return new OpenAPI()
                .info(info)
                .servers(servers);
    }
}

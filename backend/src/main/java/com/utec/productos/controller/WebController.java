package com.utec.productos.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador para manejar rutas de navegación web.
 * Redirige automáticamente a Swagger UI cuando se accede a la raíz.
 */
@Controller
@Slf4j
public class WebController {

    /**
     * Redirige la raíz de la aplicación a Swagger UI
     * GET /
     */
    @GetMapping("/")
    public String home() {
        log.info("Redirigiendo desde raíz a Swagger UI");
        return "redirect:/swagger-ui.html";
    }

    /**
     * Página de información de la API
     * GET /info
     */
    @GetMapping("/info")
    public String info() {
        log.info("Accediendo a página de información");
        return "redirect:/swagger-ui.html";
    }
}

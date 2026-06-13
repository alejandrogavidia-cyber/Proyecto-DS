# 📚 Índice Completo de Documentación

## 🎯 Inicio Rápido

- **[QUICKSTART.md](QUICKSTART.md)** ⚡
  - Empieza en 5 minutos
  - Verificación de requisitos
  - Ejecución básica
  - Primeras pruebas

---

## 📖 Documentación Principal

### [README.md](README.md) - LA GUÍA PRINCIPAL
Contiene:
- ✅ Requisitos previos (Java 21, Maven, PostgreSQL)
- ✅ Instalación paso a paso
- ✅ Configuración de base de datos
- ✅ Cómo ejecutar la aplicación
- ✅ Todos los **10 Endpoints disponibles** documentados
- ✅ Ejemplos de uso con cURL
- ✅ Estructura del proyecto
- ✅ Solución de problemas (troubleshooting)

**👉 Comienza aquí**

---

## 🏗️ Arquitectura y Diseño

### [ARQUITECTURA.md](ARQUITECTURA.md) - Explicación Detallada
- 📐 Patrón MVC explicado
- 🎯 **Principios SOLID** con ejemplos
  - Single Responsibility
  - Open/Closed
  - Liskov Substitution
  - Interface Segregation
  - Dependency Inversion
- 🔄 Estructura de capas
- 🎨 Patrones de diseño utilizados
- ♻️ Ciclo de vida de solicitudes
- ✅ Beneficios de la arquitectura

### [ESTRUCTURA.md](ESTRUCTURA.md) - Diagramas Visuales
- 📊 Diagrama ASCII de la arquitectura completa
- 🔄 Flujo de datos (ejemplo: crear producto)
- 📁 Estructura detallada de carpetas
- 🔗 Conexiones entre componentes
- ⏱️ Ciclo de vida de la aplicación

---

## 💻 Desarrollo

### [MEJORES_PRACTICAS.md](MEJORES_PRACTICAS.md) - Convenciones de Código
- 📝 Nombres de clases y métodos
- 📋 Estructura estándar de métodos
- ✅ Validación en capas
- 📊 Logging estándar
- 🎯 Manejo de excepciones
- 📝 DTO vs Entity
- 🔐 Seguridad
- 📈 Performance
- ✅ DO's and DON'Ts

### [EXTENSION.md](EXTENSION.md) - Cómo Agregar Características
- 🏗️ Agregar nueva entidad (paso a paso)
- 🔗 Agregar relaciones
- ✅ Agregar validaciones personalizadas
- 🔍 Agregar búsquedas avanzadas
- 🔐 Agregar Spring Security
- 📊 Agregar paginación
- 📋 Agregar auditoría

---

## 📋 Resumen y Referencia

### [SUMMARY.md](SUMMARY.md) - Resumen General
- ✨ Lo que se ha creado
- 🎯 Características implementadas
- 📋 Checklist de instalación
- 📖 Documentación disponible
- 🔗 Enlaces útiles
- 💡 Próximas mejoras (Roadmap)
- 🐛 Troubleshooting

### [ESTRUCTURA.md](ESTRUCTURA.md) - Referencia Visual
- Ver diagramas del sistema
- Ver estructura de carpetas
- Ver flujos de datos

---

## 🧪 Testing y Pruebas

### [Productos-API.postman_collection.json](Productos-API.postman_collection.json)
- 📮 Colección de Postman
- 10 endpoints ya configurados
- Ejemplos listos para probar
- **Cómo importar:**
  1. Abrir Postman
  2. File → Import
  3. Seleccionar este archivo
  4. ¡Listo para usar!

---

## 🛠️ Configuración y Base de Datos

### [.env.example](.env.example)
- Variables de entorno (plantilla)
- Copiar a `.env` para desarrollo local

### [init-db.sql](init-db.sql)
- Script SQL para inicializar base de datos
- Crea tabla `productos` con índices
- Inserta datos de ejemplo
- **Cómo usar:**
  ```bash
  psql -U postgres -d productos_db < init-db.sql
  ```

### [application.yml](src/main/resources/application.yml)
- Configuración principal de la aplicación
- PostgreSQL connection
- JPA/Hibernate config
- Logging
- Swagger config

### [application-dev.yml](src/main/resources/application-dev.yml)
- Configuración para desarrollo
- Base de datos de desarrollo
- Logging detallado

### [application-prod.yml](src/main/resources/application-prod.yml)
- Configuración para producción
- Variables de entorno
- Seguridad optimizada

---

## 📂 Código Fuente

### Entidades (Entity)
- **[Producto.java](src/main/java/com/utec/productos/entity/Producto.java)**
  - Mapeo JPA a tabla PostgreSQL
  - Callbacks @PrePersist, @PreUpdate
  - Campos: id, nombre, descripcion, precio, stock, timestamps

### DTOs (Data Transfer Objects)
- **[ProductoDTO.java](src/main/java/com/utec/productos/dto/ProductoDTO.java)**
  - Validaciones de entrada (@NotBlank, @Positive, @Min)
  - Documentación Swagger (@Schema)
  - Transferencia entre capas

### Repositorios (Data Access)
- **[ProductoRepository.java](src/main/java/com/utec/productos/repository/ProductoRepository.java)**
  - Extiende JpaRepository
  - Métodos CRUD automáticos
  - Métodos personalizados con @Query

### Servicios (Business Logic)
- **[IProductoService.java](src/main/java/com/utec/productos/service/IProductoService.java)**
  - Interfaz del servicio
  - Contratos de negocio

- **[ProductoService.java](src/main/java/com/utec/productos/service/ProductoService.java)**
  - Implementación del servicio
  - Validaciones de negocio
  - Transacciones
  - Conversión Entity ↔ DTO

### Controladores (REST API)
- **[ProductoController.java](src/main/java/com/utec/productos/controller/ProductoController.java)**
  - 10 endpoints CRUD
  - Anotaciones Swagger completas
  - Logging de operaciones

### Manejo de Excepciones
- **[GlobalExceptionHandler.java](src/main/java/com/utec/productos/exception/GlobalExceptionHandler.java)**
  - Manejo centralizado
  - Respuestas de error consistentes

- **[ProductoNoEncontradoException.java](src/main/java/com/utec/productos/exception/ProductoNoEncontradoException.java)**
- **[ProductoValidacionException.java](src/main/java/com/utec/productos/exception/ProductoValidacionException.java)**

### Configuración
- **[OpenAPIConfig.java](src/main/java/com/utec/productos/config/OpenAPIConfig.java)**
  - Configuración de Swagger/OpenAPI 3.0
  - Metadatos de la API

### Aplicación Principal
- **[ProductosApplication.java](src/main/java/com/utec/productos/ProductosApplication.java)**
  - Clase principal (@SpringBootApplication)
  - Punto de entrada

---

## 🔗 Endpoints Disponibles

| # | Método | Endpoint | Descripción |
|---|--------|----------|-------------|
| 1 | GET | `/api/v1/productos` | Listar todos |
| 2 | POST | `/api/v1/productos` | Crear |
| 3 | GET | `/api/v1/productos/{id}` | Obtener por ID |
| 4 | PUT | `/api/v1/productos/{id}` | Actualizar |
| 5 | DELETE | `/api/v1/productos/{id}` | Eliminar |
| 6 | GET | `/api/v1/productos/buscar/nombre` | Buscar por nombre |
| 7 | GET | `/api/v1/productos/buscar/precio` | Buscar por precio |
| 8 | GET | `/api/v1/productos/stock/disponible` | Stock disponible |
| 9 | GET | `/api/v1/productos/stock/bajo` | Bajo stock |
| 10 | GET | `/api/v1/productos/estadisticas` | Estadísticas |

**Documentación interactiva:** http://localhost:8080/swagger-ui.html

---

## 🚀 Flujo de Lectura Recomendado

### Para Principiantes:
1. 📖 [README.md](README.md) - Entender el proyecto
2. ⚡ [QUICKSTART.md](QUICKSTART.md) - Ejecutar rápido
3. 🏗️ [ARQUITECTURA.md](ARQUITECTURA.md) - Entender diseño
4. 💻 [MEJORES_PRACTICAS.md](MEJORES_PRACTICAS.md) - Aprender convenciones

### Para Desarrolladores:
1. 📐 [ESTRUCTURA.md](ESTRUCTURA.md) - Diagramas
2. 🏗️ [ARQUITECTURA.md](ARQUITECTURA.md) - Diseño detallado
3. 💻 [MEJORES_PRACTICAS.md](MEJORES_PRACTICAS.md) - Codificación
4. 🚀 [EXTENSION.md](EXTENSION.md) - Agregar features

### Para DevOps/Deployment:
1. 📖 [README.md](README.md) - Instalación
2. 🛠️ [application.yml](src/main/resources/application.yml) - Configuración
3. 📊 [ARQUITECTURA.md](ARQUITECTURA.md) - Entender componentes

---

## 🎯 Buscar por Tópico

### Instalación y Setup
- [README.md - Requisitos](README.md#requisitos-previos)
- [README.md - Instalación](README.md#instalación-y-configuración)
- [QUICKSTART.md](QUICKSTART.md)

### Endpoints y API
- [README.md - Documentación API](README.md#documentación-de-la-api---swaggeropenapi)
- [Postman Collection](Productos-API.postman_collection.json)

### Arquitectura
- [ARQUITECTURA.md](ARQUITECTURA.md)
- [ESTRUCTURA.md](ESTRUCTURA.md)
- [README.md - Arquitectura MVC](README.md#arquitectura-mvc)

### Código y Desarrollo
- [MEJORES_PRACTICAS.md](MEJORES_PRACTICAS.md)
- [EXTENSION.md](EXTENSION.md)
- Código en [src/main/java](src/main/java/com/utec/productos/)

### Principios SOLID
- [ARQUITECTURA.md - Principios SOLID](ARQUITECTURA.md#principios-solid)

### Solución de Problemas
- [README.md - Troubleshooting](README.md#solución-de-problemas)
- [SUMMARY.md - Troubleshooting](SUMMARY.md#troubleshooting)

---

## 📞 Información de Contacto

- **Institución:** UTEC - Universidad de Ingeniería y Tecnología
- **Curso:** Diseño de Software - Semana 07
- **Email:** desarrollo@utec.edu.pe
- **Web:** https://www.utec.edu.pe

---

## 📄 Archivos de Configuración

```
backend/
├── pom.xml                                    # Maven
├── .gitignore                                 # Git
├── .env.example                               # Variables de entorno
├── init-db.sql                                # BD inicial
└── Productos-API.postman_collection.json      # Postman
```

---

## 🎓 Objetivos de Aprendizaje

Con esta aplicación aprenderás:
- ✅ Arquitectura MVC con Spring Boot
- ✅ Principios SOLID aplicados
- ✅ JPA/Hibernate para BD
- ✅ REST API design
- ✅ Documentación con Swagger
- ✅ Validaciones y manejo de errores
- ✅ Logging y debugging
- ✅ PostgreSQL
- ✅ Maven para gestión de dependencias
- ✅ Java 21 features

---

## 🆘 ¿Necesitas Ayuda?

1. **Problemas de instalación:** Ver [README.md](README.md#solución-de-problemas)
2. **Problemas de código:** Ver [MEJORES_PRACTICAS.md](MEJORES_PRACTICAS.md)
3. **Entender la arquitectura:** Ver [ARQUITECTURA.md](ARQUITECTURA.md)
4. **Agregar features:** Ver [EXTENSION.md](EXTENSION.md)
5. **Empezar rápido:** Ver [QUICKSTART.md](QUICKSTART.md)

---

**¡Gracias por usar Productos API!** 🚀

**Última actualización:** Enero 2024

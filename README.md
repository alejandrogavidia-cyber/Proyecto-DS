# ⚡ Vertex Electronics — Sistema de Gestión de Productos

Aplicación fullstack para la gestión del catálogo de componentes electrónicos de **Vertex Electronics**, una empresa que vende componentes a estudiantes y universidades.

---

## Índice

- [Stack Tecnológico](#stack-tecnológico)
- [Backend (Java / Spring Boot)](#backend-java--spring-boot)
  - [Requisitos previos](#requisitos-previos)
  - [Crear la base de datos](#crear-la-base-de-datos)
  - [Configuración](#configuración)
  - [Ejecutar el backend](#ejecutar-el-backend)
  - [Documentación de endpoints](#documentación-de-endpoints)
- [Frontend (React)](#frontend-react)
  - [Instalar dependencias](#instalar-dependencias)
  - [Ejecutar el frontend](#ejecutar-el-frontend)
- [Arquitectura del proyecto](#arquitectura-del-proyecto)

---

## Stack Tecnológico

| Capa       | Tecnología                                  |
|------------|---------------------------------------------|
| Backend    | Java 21 · Spring Boot 3.2 · Maven           |
| Base datos | PostgreSQL 17+                              |
| ORM        | JPA / Hibernate                             |
| Docs API   | SpringDoc OpenAPI 3 (Swagger UI)            |
| Frontend   | React 18 · Axios · CSS Moderno              |

---

## Backend (Java / Spring Boot)

### Requisitos previos

| Herramienta    | Versión mínima | Descarga                                      |
|----------------|----------------|-----------------------------------------------|
| JDK            | 21             | https://adoptium.net/                         |
| PostgreSQL     | 17+            | https://www.postgresql.org/download/          |
| Maven          | 3.9+           | https://maven.apache.org/download.cgi         |

### Crear la base de datos

Conéctate a PostgreSQL y ejecuta:

```sql
CREATE DATABASE vertex_db;
```

### Configuración

El archivo de configuración principal es `backend/src/main/resources/application.yml`.  
Ajusta las credenciales si difieren de las predeterminadas:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/vertex_db
    username: postgres      # ← tu usuario
    password: Utec123       # ← tu contraseña

server:
  port: 8080
```

> Hibernate crea la tabla `producto` automáticamente gracias a `ddl-auto: update`.

### Ejecutar el backend

Desde la carpeta `backend/`:

```bash
# Con Maven Wrapper (recomendado, no necesita Maven instalado)
./mvnw spring-boot:run

# Con Maven instalado
mvn spring-boot:run

# Generar JAR y ejecutar
mvn clean package -DskipTests
java -jar target/productos-api-1.0.0.jar
```

El servidor inicia en **http://localhost:8080**.  
La raíz `/` redirige automáticamente a Swagger UI.

---

## Documentación de endpoints

Swagger UI disponible en: **http://localhost:8080/swagger-ui.html**  
Especificación OpenAPI JSON: **http://localhost:8080/v3/api-docs**

### Entidad: `producto`

| Campo       | Tipo    | Restricciones                |
|-------------|---------|------------------------------|
| id          | Long    | Auto-incremental, PK         |
| nombre      | String  | No nulo, máx. 100 caracteres |
| descripcion | String  | Texto libre                  |
| precio      | Decimal | No nulo, mayor a 0           |
| stock       | Integer | No nulo, mayor o igual a 0   |

---

### `POST /api/productos` — Crear producto

Crea un nuevo producto en el catálogo.

**Request Body:**
```json
{
  "nombre": "Arduino Uno R3",
  "descripcion": "Microcontrolador ATmega328P ideal para prototipado",
  "precio": 45.90,
  "stock": 120
}
```

**Respuesta 201 Created:**
```json
{
  "id": 1,
  "nombre": "Arduino Uno R3",
  "descripcion": "Microcontrolador ATmega328P ideal para prototipado",
  "precio": 45.90,
  "stock": 120,
  "fechaCreacion": "2024-05-22T10:30:00",
  "fechaActualizacion": "2024-05-22T10:30:00"
}
```

**Respuesta 400 Bad Request** (validación fallida):
```json
{
  "timestamp": "2024-05-22T10:30:00",
  "status": 400,
  "error": "Validación Fallida",
  "message": "El precio debe ser mayor a 0"
}
```

---

### `GET /api/productos` — Listar todos

Retorna la lista completa de productos.

**Respuesta 200 OK:**
```json
[
  {
    "id": 1,
    "nombre": "Arduino Uno R3",
    "descripcion": "Microcontrolador ATmega328P",
    "precio": 45.90,
    "stock": 120
  },
  {
    "id": 2,
    "nombre": "Raspberry Pi 4 Model B",
    "descripcion": "Computadora de placa única con 4GB RAM",
    "precio": 280.00,
    "stock": 30
  }
]
```

---

### `GET /api/productos/{id}` — Obtener por ID

**Parámetro de ruta:** `id` (Long)

**Respuesta 200 OK:**
```json
{
  "id": 1,
  "nombre": "Arduino Uno R3",
  "descripcion": "Microcontrolador ATmega328P ideal para prototipado",
  "precio": 45.90,
  "stock": 120,
  "fechaCreacion": "2024-05-22T10:30:00",
  "fechaActualizacion": "2024-05-22T10:30:00"
}
```

**Respuesta 404 Not Found:**
```json
{
  "timestamp": "2024-05-22T10:30:00",
  "status": 404,
  "error": "Producto No Encontrado",
  "message": "Producto con ID 99 no encontrado"
}
```

---

### `PUT /api/productos/{id}` — Actualizar producto

**Parámetro de ruta:** `id` (Long)

**Request Body:** (misma estructura que POST)
```json
{
  "nombre": "Arduino Uno R3",
  "descripcion": "Versión mejorada con USB tipo C",
  "precio": 52.50,
  "stock": 95
}
```

**Respuesta 200 OK:** producto actualizado (misma estructura que GET por ID)

---

### `DELETE /api/productos/{id}` — Eliminar producto

**Parámetro de ruta:** `id` (Long)

**Respuesta 204 No Content:** (sin cuerpo)

**Respuesta 404 Not Found:** si el ID no existe

---

### Endpoints adicionales de búsqueda

| Método | Ruta                                    | Descripción                         |
|--------|-----------------------------------------|-------------------------------------|
| GET    | `/api/productos/buscar/nombre?nombre=X` | Búsqueda parcial por nombre         |
| GET    | `/api/productos/buscar/precio?precioMin=X&precioMax=Y` | Filtro por rango de precio |
| GET    | `/api/productos/stock/disponible`       | Productos con stock > 0             |
| GET    | `/api/productos/stock/bajo?umbral=X`    | Productos con stock ≤ umbral        |
| GET    | `/api/productos/estadisticas`           | Estadísticas generales del catálogo |

---

## Frontend (React)

### Instalar dependencias

Desde la carpeta `fronted/`:

```bash
npm install
```

### Ejecutar el frontend

```bash
npm start
```

La aplicación abre en **http://localhost:3000**.

> Asegúrate de que el backend esté corriendo en `http://localhost:8080` antes de iniciar el frontend.

### Funcionalidades de la interfaz

| Funcionalidad           | Descripción                                               |
|-------------------------|-----------------------------------------------------------|
| Listado de productos    | Tabla con ID, nombre, descripción, precio y stock coloreado |
| Crear producto          | Formulario con validaciones en tiempo real               |
| Editar producto         | Formulario pre-cargado con los datos actuales            |
| Eliminar producto       | Confirmación nativa antes de borrar                      |
| Indicador de stock      | Verde (ok) / Amarillo (≤5 uds.) / Rojo (agotado)        |
| Mensajes de estado      | Alertas de éxito o error automáticamente visibles        |
| Diseño responsive       | Adaptado a escritorio y móvil                            |

---

## Arquitectura del proyecto

```
proy2_crud/
├── backend/
│   └── src/main/java/com/utec/productos/
│       ├── ProductosApplication.java      ← Punto de entrada
│       ├── config/
│       │   ├── CorsConfig.java            ← CORS para React (puerto 3000)
│       │   └── OpenAPIConfig.java         ← Configuración Swagger
│       ├── controller/
│       │   ├── ProductoController.java    ← Endpoints REST /api/productos
│       │   └── WebController.java         ← Redirección raíz → Swagger
│       ├── service/
│       │   ├── IProductoService.java      ← Interfaz de servicio (SOLID)
│       │   └── ProductoService.java       ← Lógica de negocio
│       ├── repository/
│       │   └── ProductoRepository.java    ← JPA + queries personalizadas
│       ├── entity/
│       │   └── Producto.java              ← Entidad JPA (tabla: producto)
│       ├── dto/
│       │   └── ProductoDTO.java           ← DTO con validaciones Bean
│       └── exception/
│           ├── GlobalExceptionHandler.java
│           ├── ProductoNoEncontradoException.java
│           └── ProductoValidacionException.java
│
└── fronted/
    ├── public/
    │   └── index.html
    └── src/
        ├── index.js
        ├── App.js                         ← Estado global y navegación
        ├── App.css                        ← Estilos modernos (Flexbox/Grid)
        ├── services/
        │   └── api.js                     ← Capa de comunicación con el backend
        └── components/
            ├── ProductList.js             ← Tabla de productos
            └── ProductForm.js             ← Formulario crear/editar
```

---

## Principios SOLID aplicados

| Principio               | Aplicación en el proyecto                                      |
|-------------------------|----------------------------------------------------------------|
| **S** ingle Responsibility | Cada clase tiene una única responsabilidad (Controller, Service, Repository, DTO separados) |
| **O** pen/Closed        | Servicio implementa interfaz; se puede extender sin modificar |
| **L** iskov Substitution | `ProductoService` implementa correctamente `IProductoService` |
| **I** nterface Segregation | Interfaces pequeñas y cohesivas                              |
| **D** ependency Inversion | Controller depende de `IProductoService`, no de la implementación |

---

## Notas de configuración

- **Contraseña de BD:** por defecto `Utec123`. Cámbiala en `application.yml` según tu entorno.
- **CORS:** configurado para aceptar peticiones desde `http://localhost:3000`. Si cambias el puerto del frontend, actualiza `CorsConfig.java`.
- **Tabla:** Hibernate crea automáticamente la tabla `producto` en `vertex_db`. No es necesario ejecutar SQL DDL manualmente.

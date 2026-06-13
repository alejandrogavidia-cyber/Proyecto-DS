# 📦 Productos API - Aplicación CRUD con Spring Boot

Una **API RESTful** completa para la gestión de un CRUD de Productos, desarrollada con arquitectura **MVC** utilizando **Spring Boot 3.2**, **Java 21**, **PostgreSQL 17+** y **JPA**. Implementa los principios **SOLID** y documentación con **Swagger/OpenAPI 3.0**.

## 🎯 Características

- ✅ **CRUD Completo**: Crear, Leer, Actualizar y Eliminar productos
- ✅ **Arquitectura MVC**: Separation of concerns con capas bien definidas
- ✅ **Spring Boot 3.2**: Framework actualizado con las últimas características
- ✅ **Java 21**: Utilizando las características más recientes del lenguaje
- ✅ **PostgreSQL 17+**: Base de datos relacional robusta
- ✅ **JPA/Hibernate**: ORM para mapeo objeto-relacional
- ✅ **Swagger/OpenAPI 3.0**: Documentación interactiva de API
- ✅ **Principios SOLID**: Código limpio y mantenible
- ✅ **Manejo de Excepciones**: Centralizado y consistente
- ✅ **Validaciones**: En capas DTO y de negocio
- ✅ **Logging**: Trazabilidad completa de operaciones
- ✅ **Búsquedas Avanzadas**: Por nombre, precio, stock
- ✅ **Estadísticas**: Datos agregados de productos

## 📋 Requisitos Previos

### Software Requerido

1. **Java 21 JDK**
   - Descargar desde: https://www.oracle.com/java/technologies/downloads/#java21
   - O usar OpenJDK 21 desde: https://jdk.java.net/21/

2. **Maven 3.8.0+**
   - Descargar desde: https://maven.apache.org/download.cgi
   - Instrucciones de instalación: https://maven.apache.org/install.html

3. **PostgreSQL 17+**
   - Descargar desde: https://www.postgresql.org/download/
   - Versión recomendada: PostgreSQL 17 o superior

4. **Git** (Opcional, para clonar repositorios)
   - Descargar desde: https://git-scm.com/

### Validar Instalaciones

```bash
# Validar Java
java -version
# Debe mostrar: openjdk version "21.x.x" (o similar)

# Validar Maven
mvn --version
# Debe mostrar la versión de Maven y Java

# Validar PostgreSQL
psql --version
# Debe mostrar: psql (PostgreSQL) 17.x (o superior)
```

## 🚀 Instalación y Configuración

### 1. Crear Base de Datos en PostgreSQL

```bash
# Conectarse a PostgreSQL (como superusuario)
psql -U postgres

# En la consola de PostgreSQL, ejecutar:
CREATE DATABASE productos_db;
CREATE DATABASE productos_db_dev;

# Salir
\q
```

Alternativa con una sola línea:

```bash
psql -U postgres -c "CREATE DATABASE productos_db;"
psql -U postgres -c "CREATE DATABASE productos_db_dev;"
```

### 2. Clonar o Descargar el Proyecto

```bash
# Si tienes Git instalado
git clone <url-del-repositorio>
cd backend

# O descargar el archivo ZIP y extraer
```

### 3. Compilar el Proyecto

```bash
# Navegar al directorio del proyecto
cd backend

# Compilar con Maven
mvn clean compile

# O compilar y generar el JAR
mvn clean package
```

### 4. Configurar Variables de Conexión (Opcional)

Por defecto, la aplicación se conecta a PostgreSQL con:
- **Host**: localhost
- **Puerto**: 5432
- **Usuario**: postgres
- **Contraseña**: password
- **Base de Datos**: productos_db

Si necesitas cambiar estas credenciales, edita el archivo `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/productos_db
    username: tu_usuario_postgres
    password: tu_contraseña_postgres
```

## ▶️ Ejecutar la Aplicación

### Opción 1: Ejecutar con Maven

```bash
# Ejecutar directamente
mvn spring-boot:run

# O ejecutar en modo desarrollo (profile dev)
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

### Opción 2: Ejecutar el JAR

```bash
# Primero compilar
mvn clean package

# Luego ejecutar
java -jar target/productos-api-1.0.0.jar

# Con perfil específico
java -jar target/productos-api-1.0.0.jar --spring.profiles.active=dev
```

### Opción 3: Desde IDE (IntelliJ IDEA o Eclipse)

1. Abrir el proyecto en el IDE
2. Hacer clic derecho en `ProductosApplication.java`
3. Seleccionar "Run" o "Debug"

### ✅ Verificar que la Aplicación está Corriendo

La aplicación debería estar disponible en: **http://localhost:8080**

```bash
# Hacer una solicitud de prueba
curl http://localhost:8080/api/v1/productos

# Si todo está correcto, debería retornar [] (lista vacía)
```

## 📚 Documentación de la API - Swagger/OpenAPI

### Acceder a Swagger UI

Una vez que la aplicación esté corriendo, acceder a:

**http://localhost:8080/swagger-ui.html**

O también disponible en:

**http://localhost:8080/v3/api-docs** (en formato JSON)

### Endpoints CRUD Principales

#### 1️⃣ **Listar Todos los Productos**
```
GET /api/v1/productos
```
- **Descripción**: Obtiene la lista de todos los productos
- **Respuesta**: 200 OK
- **Ejemplo de respuesta**:
```json
[
  {
    "id": 1,
    "nombre": "Laptop Dell",
    "descripcion": "Laptop Dell Inspiron 15",
    "precio": 899.99,
    "stock": 50,
    "fechaCreacion": "2024-01-15T10:30:00",
    "fechaActualizacion": "2024-01-15T10:30:00"
  }
]
```

#### 2️⃣ **Obtener Producto por ID**
```
GET /api/v1/productos/{id}
```
- **Descripción**: Obtiene un producto específico por su ID
- **Parámetros**:
  - `id` (Path): ID del producto (requerido)
- **Respuesta**: 200 OK o 404 Not Found
- **Ejemplo**:
```
GET /api/v1/productos/1
```

#### 3️⃣ **Crear Nuevo Producto**
```
POST /api/v1/productos
```
- **Descripción**: Crea un nuevo producto
- **Content-Type**: application/json
- **Body (requerido)**:
```json
{
  "nombre": "Monitor LG 27\"",
  "descripcion": "Monitor LG 4K UltraWide",
  "precio": 299.99,
  "stock": 25
}
```
- **Respuesta**: 201 Created
- **Ejemplo de respuesta**:
```json
{
  "id": 2,
  "nombre": "Monitor LG 27\"",
  "descripcion": "Monitor LG 4K UltraWide",
  "precio": 299.99,
  "stock": 25,
  "fechaCreacion": "2024-01-15T11:45:00",
  "fechaActualizacion": "2024-01-15T11:45:00"
}
```

#### 4️⃣ **Actualizar Producto**
```
PUT /api/v1/productos/{id}
```
- **Descripción**: Actualiza un producto existente
- **Parámetros**:
  - `id` (Path): ID del producto a actualizar (requerido)
- **Content-Type**: application/json
- **Body (requerido)**:
```json
{
  "nombre": "Monitor LG 27\" 4K",
  "descripcion": "Monitor LG 4K UltraWide - Actualizado",
  "precio": 349.99,
  "stock": 20
}
```
- **Respuesta**: 200 OK
- **Ejemplo**:
```
PUT /api/v1/productos/2
```

#### 5️⃣ **Eliminar Producto**
```
DELETE /api/v1/productos/{id}
```
- **Descripción**: Elimina un producto
- **Parámetros**:
  - `id` (Path): ID del producto a eliminar (requerido)
- **Respuesta**: 204 No Content
- **Ejemplo**:
```
DELETE /api/v1/productos/1
```

### 🔍 Endpoints de Búsqueda y Filtros

#### 6️⃣ **Buscar por Nombre**
```
GET /api/v1/productos/buscar/nombre?nombre=texto
```
- **Descripción**: Busca productos cuyo nombre contenga el texto especificado
- **Parámetros**:
  - `nombre` (Query): Texto de búsqueda (requerido)
- **Respuesta**: 200 OK
- **Ejemplo**:
```
GET /api/v1/productos/buscar/nombre?nombre=laptop
```

#### 7️⃣ **Buscar por Rango de Precio**
```
GET /api/v1/productos/buscar/precio?precioMin=100&precioMax=1000
```
- **Descripción**: Busca productos dentro del rango de precio especificado
- **Parámetros**:
  - `precioMin` (Query): Precio mínimo (requerido)
  - `precioMax` (Query): Precio máximo (requerido)
- **Respuesta**: 200 OK
- **Ejemplo**:
```
GET /api/v1/productos/buscar/precio?precioMin=200&precioMax=500
```

#### 8️⃣ **Productos con Stock Disponible**
```
GET /api/v1/productos/stock/disponible
```
- **Descripción**: Obtiene productos que tienen stock mayor a 0
- **Respuesta**: 200 OK
- **Ejemplo**:
```
GET /api/v1/productos/stock/disponible
```

#### 9️⃣ **Productos con Bajo Stock**
```
GET /api/v1/productos/stock/bajo?umbral=10
```
- **Descripción**: Obtiene productos con stock menor o igual al umbral
- **Parámetros**:
  - `umbral` (Query): Cantidad considerada como bajo stock (requerido)
- **Respuesta**: 200 OK
- **Ejemplo**:
```
GET /api/v1/productos/stock/bajo?umbral=10
```

#### 🔟 **Estadísticas de Productos**
```
GET /api/v1/productos/estadisticas
```
- **Descripción**: Obtiene estadísticas agregadas de los productos
- **Respuesta**: 200 OK
- **Ejemplo de respuesta**:
```json
{
  "totalProductos": 15,
  "productosConStock": 12,
  "productosAgotados": 3,
  "precioPromedio": 450.75,
  "precioMaximo": 999.99,
  "precioMinimo": 50.00,
  "stockTotal": 450
}
```

## 📝 Ejemplos de Uso con cURL

### Crear un Producto
```bash
curl -X POST http://localhost:8080/api/v1/productos \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Teclado Mecánico RGB",
    "descripcion": "Teclado mecánico con switches Cherry MX",
    "precio": 149.99,
    "stock": 30
  }'
```

### Listar Todos
```bash
curl http://localhost:8080/api/v1/productos
```

### Obtener por ID
```bash
curl http://localhost:8080/api/v1/productos/1
```

### Actualizar
```bash
curl -X PUT http://localhost:8080/api/v1/productos/1 \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Teclado Mecánico RGB Pro",
    "descripcion": "Teclado mecánico con switches Cherry MX - Versión Pro",
    "precio": 179.99,
    "stock": 25
  }'
```

### Eliminar
```bash
curl -X DELETE http://localhost:8080/api/v1/productos/1
```

### Buscar por Nombre
```bash
curl http://localhost:8080/api/v1/productos/buscar/nombre?nombre=teclado
```

### Buscar por Precio
```bash
curl http://localhost:8080/api/v1/productos/buscar/precio?precioMin=100&precioMax=500
```

## 📊 Estructura del Proyecto

```
backend/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/utec/productos/
│   │   │       ├── ProductosApplication.java       # Clase principal
│   │   │       ├── entity/
│   │   │       │   └── Producto.java                # Entidad JPA
│   │   │       ├── dto/
│   │   │       │   └── ProductoDTO.java             # Data Transfer Object
│   │   │       ├── repository/
│   │   │       │   └── ProductoRepository.java      # Acceso a datos
│   │   │       ├── service/
│   │   │       │   ├── IProductoService.java        # Interfaz de servicio
│   │   │       │   └── ProductoService.java         # Implementación
│   │   │       ├── controller/
│   │   │       │   └── ProductoController.java      # REST Controller
│   │   │       ├── exception/
│   │   │       │   ├── GlobalExceptionHandler.java  # Manejo de excepciones
│   │   │       │   ├── ProductoNoEncontradoException.java
│   │   │       │   └── ProductoValidacionException.java
│   │   │       └── config/
│   │   │           └── OpenAPIConfig.java           # Configuración Swagger
│   │   └── resources/
│   │       ├── application.yml                      # Configuración principal
│   │       ├── application-dev.yml                  # Perfil desarrollo
│   │       └── application-prod.yml                 # Perfil producción
│   └── test/                                         # Tests (cuando aplique)
└── pom.xml                                           # Gestión de dependencias Maven
```

## 🏗️ Arquitectura MVC

```
┌─────────────────────────────────────────────────────┐
│            REST API - Controllers                   │
│  (ProductoController)                               │
└───────────────────┬─────────────────────────────────┘
                    │
                    ▼
┌─────────────────────────────────────────────────────┐
│            Business Logic - Services                │
│  (IProductoService, ProductoService)                │
└───────────────────┬─────────────────────────────────┘
                    │
                    ▼
┌─────────────────────────────────────────────────────┐
│         Data Access - Repositories                  │
│  (ProductoRepository - extends JpaRepository)       │
└───────────────────┬─────────────────────────────────┘
                    │
                    ▼
┌─────────────────────────────────────────────────────┐
│              PostgreSQL Database                    │
│  (tabla: productos)                                 │
└─────────────────────────────────────────────────────┘
```

## 💡 Principios SOLID Aplicados

### 1. **Single Responsibility Principle (SRP)**
- Cada clase tiene una única responsabilidad
- `ProductoEntity`: Solo representa datos
- `ProductoDTO`: Solo transferencia de datos
- `ProductoRepository`: Solo acceso a datos
- `ProductoService`: Solo lógica de negocio
- `ProductoController`: Solo manejo de requests HTTP

### 2. **Open/Closed Principle (OCP)**
- Las clases están abiertas para extensión, cerradas para modificación
- Uso de interfaces (`IProductoService`) permite múltiples implementaciones

### 3. **Liskov Substitution Principle (LSP)**
- `ProductoService` implementa correctamente `IProductoService`
- Las excepciones personalizadas extienden `RuntimeException`

### 4. **Interface Segregation Principle (ISP)**
- `IProductoService` define una interfaz específica
- DTOs específicos para cada operación
- Métodos granulares en el repository

### 5. **Dependency Inversion Principle (DIP)**
- El servicio depende de la interfaz `ProductoRepository`
- El controlador depende de la interfaz `IProductoService`
- Inyección de dependencias mediante constructor

## ⚙️ Configuración Avanzada

### Cambiar Puerto de la Aplicación

Editar `application.yml`:
```yaml
server:
  port: 9090  # Cambiar a puerto deseado
```

### Cambiar Base de Datos

Editar `application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://tu_host:tu_puerto/tu_bd
    username: tu_usuario
    password: tu_contraseña
```

### Habilitar SQL Logging

Editar `application.yml`:
```yaml
logging:
  level:
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
```

## 🐛 Solución de Problemas

### Error: "Connection refused" (PostgreSQL)
```
Solución: Verificar que PostgreSQL está corriendo
- Windows: Iniciar el servicio PostgreSQL en Servicios
- Linux: sudo systemctl start postgresql
- macOS: brew services start postgresql
```

### Error: "Could not find or load main class"
```
Solución: Ejecutar mvn clean compile primero
```

### Error: "Database does not exist"
```
Solución: Crear la base de datos
psql -U postgres -c "CREATE DATABASE productos_db;"
```

### Error: "User or role 'postgres' does not exist"
```
Solución: Cambiar el usuario en application.yml a uno existente
O verificar la instalación de PostgreSQL
```

## 📦 Dependencias Principales

- **Spring Boot 3.2**: Framework web
- **Spring Data JPA**: Acceso a datos
- **Hibernate**: ORM
- **PostgreSQL Driver**: Conexión a base de datos
- **Lombok**: Reduce boilerplate
- **SpringDoc OpenAPI**: Documentación Swagger
- **Validation API**: Validaciones
- **DevTools**: Desarrollo en caliente

## 🧪 Testing (Opcional)

Ejecutar tests:
```bash
mvn test
```

## 📄 Licencia

Este proyecto está bajo licencia MIT.

## 👨‍💻 Autor

Desarrollado para UTEC - Diseño de Software  
**Semana 07 - Proyecto CRUD con Arquitectura MVC**

## 📞 Soporte

Para reportar problemas o sugerencias:
- Email: desarrollo@utec.edu.pe
- Web: https://www.utec.edu.pe

---

**¡Gracias por usar Productos API!** 🚀

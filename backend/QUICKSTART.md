# 🚀 Guía Rápida de Inicio

## 1️⃣ Pre-requisitos (Verificar Instalación)

```bash
# Java 21
java -version

# Maven
mvn --version

# PostgreSQL
psql --version
```

## 2️⃣ Crear Base de Datos

```bash
psql -U postgres
CREATE DATABASE productos_db;
\q
```

## 3️⃣ Clonar/Descargar Proyecto

```bash
cd backend
```

## 4️⃣ Compilar Proyecto

```bash
mvn clean compile
```

## 5️⃣ Ejecutar Aplicación

```bash
mvn spring-boot:run
```

## 6️⃣ Acceder a Swagger UI

Abrir en navegador:
```
http://localhost:8080/swagger-ui.html
```

## 7️⃣ Probar la API

### Crear Producto
```bash
curl -X POST http://localhost:8080/api/v1/productos \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Laptop",
    "descripcion": "Laptop de prueba",
    "precio": 999.99,
    "stock": 10
  }'
```

### Listar Productos
```bash
curl http://localhost:8080/api/v1/productos
```

### Obtener por ID
```bash
curl http://localhost:8080/api/v1/productos/1
```

### Buscar por Nombre
```bash
curl http://localhost:8080/api/v1/productos/buscar/nombre?nombre=laptop
```

### Obtener Estadísticas
```bash
curl http://localhost:8080/api/v1/productos/estadisticas
```

---

## 📋 Endpoints Disponibles

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/v1/productos` | Listar todos |
| POST | `/api/v1/productos` | Crear |
| GET | `/api/v1/productos/{id}` | Obtener por ID |
| PUT | `/api/v1/productos/{id}` | Actualizar |
| DELETE | `/api/v1/productos/{id}` | Eliminar |
| GET | `/api/v1/productos/buscar/nombre?nombre=x` | Buscar por nombre |
| GET | `/api/v1/productos/buscar/precio?precioMin=x&precioMax=y` | Buscar por precio |
| GET | `/api/v1/productos/stock/disponible` | Stock disponible |
| GET | `/api/v1/productos/stock/bajo?umbral=x` | Bajo stock |
| GET | `/api/v1/productos/estadisticas` | Estadísticas |

---

## 🔧 Troubleshooting

**Error: Connection refused**
```
Solución: Iniciar PostgreSQL
```

**Error: Database does not exist**
```
Solución: Ejecutar CREATE DATABASE productos_db;
```

**Error: Maven not found**
```
Solución: Agregar Maven al PATH del sistema
```

**Error de Puerto en Uso (8080)**
```
Solución: Cambiar puerto en application.yml
server:
  port: 9090
```

---

**¡Listo para usar!** 🎉

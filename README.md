# Microservicio de Productos (de.pruebas)

Microservicio REST hecho con Spring Boot que gestiona un catálogo de **productos**. Hace el CRUD completo: crear, leer, editar y eliminar. Los datos se guardan en una base de datos PostgreSQL.

> ⚠️ **Es un proyecto de pruebas.** La API no pide autenticación: cualquiera con acceso al puerto puede crear, editar y borrar productos. No lo despliegues así en producción.

## Qué hace

Ofrece una API HTTP en `/api/productos` para administrar productos (nombre, descripción y precio). Otras aplicaciones la consumen enviando y recibiendo JSON. Puede ser un frontend, otro microservicio o Postman.

## Tecnologías

| Componente | Versión / detalle |
|---|---|
| Java | 21 |
| Spring Boot | 4.2.0 |
| Spring Web MVC | API REST |
| Spring Data JPA + Hibernate | Acceso a la base de datos sin escribir SQL |
| Spring Security | Configurado para permitir todas las peticiones |
| PostgreSQL | Base de datos (alojada en Aiven, con SSL) |
| Lombok | Genera getters, setters y constructores |
| Maven | Compilación (`mvnw` incluido) |

## Estructura del proyecto

```
src/main/java/backend/de/pruebas/
├── Application.java              Punto de entrada: arranca la aplicación
├── config/
│   └── SecurityConfig.java       Configuración de seguridad (todo permitido)
├── controller/
│   └── ProductoController.java   Endpoints HTTP: recibe peticiones y devuelve ResponseEntity
├── model/
│   └── Producto.java             Entidad JPA = tabla "productos"
├── repository/
│   └── ProductoRepository.java   Acceso a la base de datos (Spring Data JPA)
└── service/
    └── ProductoService.java      Lógica de negocio
```

Una petición pasa por las capas en este orden:

```
Cliente ─HTTP/JSON─► Controller ─► Service ─► Repository ─► PostgreSQL
```

## Modelo de datos

Tabla **`productos`**:

| Columna | Tipo | Obligatorio | Campo en el JSON | Descripción |
|---|---|---|---|---|
| `id_producto` | bigint (autoincremental) | Sí (PK) | `id` | Identificador único |
| `nombre` | varchar(100) | Sí | `nombre` | Nombre del producto |
| `descripcion` | varchar(255) | No | `descripcion` | Descripción |
| `precio` | double | Sí | `precio` | Precio |

Hibernate crea la tabla automáticamente al arrancar (`ddl-auto=update`).

## API

URL base: `http://localhost:8080/api/productos`

| Operación | Método | Ruta | Cuerpo | Respuesta OK | Errores |
|---|---|---|---|---|---|
| Listar todos | `GET` | `/api/productos` | — | `200 OK` + lista | — |
| Obtener uno | `GET` | `/api/productos/{id}` | — | `200 OK` + producto | `404` |
| Crear | `POST` | `/api/productos` | Producto | `201 Created` + producto + cabecera `Location` | `500` si faltan campos obligatorios |
| Editar | `PUT` | `/api/productos/{id}` | Producto | `200 OK` + producto | `404` |
| Eliminar | `DELETE` | `/api/productos/{id}` | — | `204 No Content` | `404` |

### Cuerpo de la petición (POST / PUT)

```json
{
  "nombre": "Lapiz",
  "descripcion": "HB",
  "precio": 1.5
}
```

Si envías un `id`, se ignora: al crear lo genera la base de datos, y al editar se usa el de la URL.

### Ejemplos con curl

```bash
# Crear
curl -X POST http://localhost:8080/api/productos \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Lapiz","descripcion":"HB","precio":1.5}'

# Listar
curl http://localhost:8080/api/productos

# Obtener uno
curl http://localhost:8080/api/productos/1

# Editar
curl -X PUT http://localhost:8080/api/productos/1 \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Lapiz 2B","descripcion":"Suave","precio":2.0}'

# Eliminar
curl -X DELETE http://localhost:8080/api/productos/1
```

## Configuración

La conexión a la base de datos se lee de un archivo **`.env`** en la raíz del proyecto. Este archivo no se sube a git.

```properties
DB_URL=jdbc:postgresql://<host>:<puerto>/<base_de_datos>?sslmode=require
DB_USERNAME=<usuario>
DB_PASSWORD=<contraseña>
```

En lugar del archivo también puedes definir estas tres variables como variables de entorno.

## Cómo ejecutarlo

Requisitos: Java 21 o superior, y acceso a la base de datos PostgreSQL.

```bash
# Desde la raíz del proyecto (donde está el .env)
./mvnw spring-boot:run
```

Sabrás que arrancó bien cuando veas `Started Application in X seconds`. La API queda disponible en el puerto **8080**.

## Limitaciones conocidas (pendientes para producción)

- No hay autenticación ni autorización.
- No se validan los datos de entrada: si falta un campo obligatorio, la API responde `500` en vez de `400`.
- `GET /api/productos` devuelve todos los productos de una vez, sin paginación.
- La API recibe y devuelve directamente la entidad de la base de datos, en lugar de DTOs.
- `ddl-auto=update` y `show-sql=true` son opciones pensadas para desarrollo.

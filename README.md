# Microservicio de Productos (de.pruebas)

Microservicio REST hecho con Spring Boot que gestiona un catálogo de **productos**. Hace el CRUD completo: crear, leer, editar y eliminar. Los datos se guardan en una base de datos **PostgreSQL**.

> ⚠️ **Es un proyecto de pruebas.** La API no pide autenticación: cualquiera con acceso al puerto puede crear, editar y borrar productos. No lo despliegues así en producción.

---

## Índice

1. [Qué hace](#qué-hace)
2. [Tecnologías](#tecnologías)
3. [Guía paso a paso](#guía-paso-a-paso)
4. [Estructura del proyecto](#estructura-del-proyecto)
5. [Modelo de datos](#modelo-de-datos)
6. [Endpoints de la API](#endpoints-de-la-api)
7. [Manejo de errores](#manejo-de-errores)
8. [Configuración](#configuración)
9. [Limitaciones conocidas](#limitaciones-conocidas)

---

## Qué hace

Ofrece una API HTTP en `/api/productos` para administrar productos (nombre, descripción y precio). Otras aplicaciones la consumen enviando y recibiendo JSON. Puede ser un frontend, otro microservicio o Postman.

## Tecnologías

| Componente | Versión / detalle |
|---|---|
| Java | 21 o superior |
| Spring Boot | 4.2.0 |
| Spring Web MVC | API REST |
| Spring Data JPA + Hibernate | Acceso a la base de datos sin escribir SQL |
| Spring Security | Configurado para permitir todas las peticiones |
| PostgreSQL | Base de datos (alojada en Aiven, con SSL) |
| Lombok | Genera getters, setters y constructores |
| Maven | Compilación (`mvnw` incluido, no hace falta instalar Maven) |

---

## Guía paso a paso

### Paso 1: Instalar los requisitos

- **Java 21 o superior.** Para comprobar que lo tienes instalado:
  ```bash
  java -version
  ```
- **Git**, para clonar el repositorio.
- **Una base de datos PostgreSQL.** Puede ser local o en la nube, por ejemplo [Aiven](https://aiven.io), que tiene plan gratuito.
- **Postman** (opcional), para probar la API.

### Paso 2: Clonar el repositorio

```bash
git clone https://github.com/cooper8k/Repositorio-basico-de-pruebas.git
cd Repositorio-basico-de-pruebas
```

### Paso 3: Crear el archivo `.env`

En la **raíz del proyecto** (al mismo nivel que `pom.xml`), crea un archivo llamado `.env` con los datos de tu base de datos:

```properties
DB_URL=jdbc:postgresql://<host>:<puerto>/<base_de_datos>?sslmode=require
DB_USERNAME=<usuario>
DB_PASSWORD=<contraseña>
```

Por ejemplo, con Aiven copia el *Host*, el *Port*, el *Database name*, el *User* y el *Password* desde la consola del servicio:

```properties
DB_URL=jdbc:postgresql://pg-xxxx.aivencloud.com:12345/defaultdb?sslmode=require
DB_USERNAME=avnadmin
DB_PASSWORD=tu_contraseña
```

> El archivo `.env` está en `.gitignore`, así que **nunca se sube a GitHub**. Cada persona que clone el proyecto debe crear el suyo.

Si es una base de datos local sin SSL, quita `?sslmode=require` de la URL.

### Paso 4: Revisar cómo se crean las tablas (opcional)

En `src/main/resources/application.properties` está esta línea:

```properties
spring.jpa.hibernate.ddl-auto=update
```

| Valor | Qué hace al arrancar | ¿Borra datos? |
|---|---|---|
| `update` | Crea las tablas y columnas que falten, sin borrar nada. **Es la opción recomendada en desarrollo.** | No |
| `create` | Borra las tablas y las vuelve a crear. | **Sí** |
| `create-drop` | Lo mismo que `create`, y además borra las tablas al apagar la app. | **Sí** |
| `validate` | Solo comprueba que las tablas coinciden con el modelo. Se usa en producción. | No |
| `none` | No hace nada. | No |

No necesitas crear la tabla a mano: Hibernate la crea sola en el primer arranque.

### Paso 5: Arrancar la aplicación

Desde la raíz del proyecto, que es donde está el `.env`:

**Windows (PowerShell o CMD):**
```bash
.\mvnw.cmd spring-boot:run
```

**Linux / macOS / Git Bash:**
```bash
./mvnw spring-boot:run
```

La primera vez tarda unos minutos, porque descarga las dependencias. La app está lista cuando ves en la consola:

```
Started Application in X seconds
```

La API queda disponible en **http://localhost:8080**.

> Si aparece `UnknownHostException` o `El intento de conexión falló`, revisa los datos del `.env`. Con Aiven, comprueba también que el servicio esté encendido: el plan gratuito lo apaga si no se usa.

### Paso 6: Comprobar que funciona

Abre en el navegador:

```
http://localhost:8080/api/productos
```

Debe mostrar `[]`, una lista vacía, porque aún no hay productos.

### Paso 7: Probar la API con Postman

El proyecto incluye una colección lista para importar: `postman/Productos.postman_collection.json`.

1. Abre Postman y pulsa **Import**.
2. Selecciona el archivo `postman/Productos.postman_collection.json`.
3. Aparecerá la colección **"Microservicio Productos"**, con tres carpetas:

| Carpeta | Contenido |
|---|---|
| **CRUD** | Listar, obtener, crear, editar y eliminar |
| **Cargar datos de ejemplo** | 10 productos de ejemplo |
| **Pruebas de errores** | Peticiones que provocan los errores 400, 404 y 405 |

4. **Para cargar los 10 productos de una vez:** sobre la carpeta "Cargar datos de ejemplo", pulsa **⋯ → Run folder** y luego **Run**.
5. **El id se guarda solo:** al ejecutar "Crear producto", el id creado queda en la variable `{{id}}`, que usan "Obtener", "Editar" y "Eliminar".
6. **Otra URL:** si la app no corre en `localhost:8080`, cambia la variable `baseUrl` en la pestaña **Variables** de la colección.

### Paso 8: Detener la aplicación

En la consola donde se está ejecutando, pulsa **Ctrl + C**.

---

## Estructura del proyecto

```
├── postman/
│   └── Productos.postman_collection.json   Colección de Postman para probar la API
├── src/main/java/backend/de/pruebas/
│   ├── Application.java                    Punto de entrada: arranca la aplicación
│   ├── config/
│   │   └── SecurityConfig.java             Seguridad (todo permitido, CSRF desactivado)
│   ├── controller/
│   │   └── ProductoController.java         Endpoints HTTP; devuelve ResponseEntity
│   ├── exception/
│   │   ├── ErrorResponse.java              Formato JSON de los errores
│   │   ├── GlobalExceptionHandler.java     Convierte las excepciones en respuestas HTTP
│   │   └── ProductoNotFoundException.java  Se lanza cuando el producto no existe
│   ├── model/
│   │   └── Producto.java                   Entidad JPA = tabla "productos"
│   ├── repository/
│   │   └── ProductoRepository.java         Acceso a la base de datos (Spring Data JPA)
│   └── service/
│       └── ProductoService.java            Lógica de negocio
├── src/main/resources/
│   └── application.properties              Configuración (lee el .env)
├── .env                                    Credenciales de la base de datos (NO se sube)
└── pom.xml                                 Dependencias Maven
```

### Cómo viaja una petición

```
Cliente ─HTTP/JSON─► Controller ─► Service ─► Repository ─► PostgreSQL
                         ▲
                         └── si algo falla, GlobalExceptionHandler responde con un JSON de error
```

| Capa | Responsabilidad |
|---|---|
| **Controller** | Recibe la petición HTTP, llama al servicio y arma la respuesta (`ResponseEntity`) con el código HTTP correcto. |
| **Service** | Aplica la lógica de negocio, por ejemplo lanzar un error si el producto no existe. |
| **Repository** | Lee y escribe en la base de datos. Spring Data genera el SQL automáticamente. |
| **Model** | Define la tabla y sus columnas. |
| **Exception** | Centraliza las respuestas de error. |
| **Config** | Configura la seguridad. |

---

## Modelo de datos

Tabla **`productos`**:

| Columna | Tipo | Obligatorio | Campo en el JSON | Descripción |
|---|---|---|---|---|
| `id_producto` | bigint (autoincremental) | Sí (PK) | `id` | Identificador único |
| `nombre` | varchar(100) | Sí | `nombre` | Nombre del producto |
| `descripcion` | varchar(255) | No | `descripcion` | Descripción |
| `precio` | double | Sí | `precio` | Precio |

---

## Endpoints de la API

URL base: `http://localhost:8080`

| Operación | Método | Ruta | Cuerpo | Respuesta OK | Errores |
|---|---|---|---|---|---|
| Listar todos | `GET` | `/api/productos` | — | `200 OK` + lista | — |
| Obtener uno | `GET` | `/api/productos/{id}` | — | `200 OK` + producto | `400`, `404` |
| Crear | `POST` | `/api/productos` | Producto | `201 Created` + producto + cabecera `Location` | `400` |
| Editar | `PUT` | `/api/productos/{id}` | Producto | `200 OK` + producto | `400`, `404` |
| Eliminar | `DELETE` | `/api/productos/{id}` | — | `204 No Content` | `400`, `404` |

### Cuerpo de la petición (POST / PUT)

```json
{
  "nombre": "Lapiz grafito HB",
  "descripcion": "Lapiz de madera con mina HB",
  "precio": 350
}
```

- `nombre` y `precio` son **obligatorios**. `descripcion` es opcional.
- Si envías un `id`, se ignora: al crear lo genera la base de datos, y al editar se usa el de la URL.

### Ejemplo de respuesta (POST)

```
HTTP/1.1 201 Created
Location: /api/productos/1
```
```json
{ "id": 1, "nombre": "Lapiz grafito HB", "descripcion": "Lapiz de madera con mina HB", "precio": 350.0 }
```

### Ejemplos con curl

```bash
# Crear
curl -X POST http://localhost:8080/api/productos \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Lapiz","descripcion":"HB","precio":350}'

# Listar
curl http://localhost:8080/api/productos

# Obtener uno
curl http://localhost:8080/api/productos/1

# Editar
curl -X PUT http://localhost:8080/api/productos/1 \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Lapiz 2B","descripcion":"Suave","precio":400}'

# Eliminar
curl -X DELETE http://localhost:8080/api/productos/1
```

### CORS

El controller tiene `@CrossOrigin(origins = "*")`. Así, un frontend alojado en otro dominio o puerto (por ejemplo React en `localhost:5173`) puede llamar a la API desde el navegador.

---

## Manejo de errores

Todos los errores se devuelven con el mismo formato JSON:

```json
{
  "fecha": "2026-12-06T19:44:49.51",
  "status": 404,
  "error": "Not Found",
  "mensaje": "Producto no encontrado con id: 99",
  "ruta": "/api/productos/99"
}
```

| Situación | Código |
|---|---|
| El producto no existe | `404 Not Found` |
| La ruta no existe (ej. `/api/productoss`) | `404 Not Found` |
| El id de la URL no es un número (ej. `/api/productos/abc`) | `400 Bad Request` |
| El JSON está mal formado o un campo tiene un tipo incorrecto (ej. `"precio": "abc"`) | `400 Bad Request` |
| Falta `nombre` o `precio`, o un texto supera el largo máximo | `400 Bad Request` |
| El método HTTP no está permitido en esa ruta (ej. `DELETE /api/productos`) | `405 Method Not Allowed` |
| Cualquier otro error inesperado | `500 Internal Server Error` |

En los errores 500 el cliente solo recibe un mensaje genérico. El detalle completo se registra en el log del servidor.

Todo esto lo gestiona `GlobalExceptionHandler` (`@RestControllerAdvice`), que aplica a todos los controllers del proyecto.

---

## Configuración

Archivo `src/main/resources/application.properties`:

| Propiedad | Valor | Para qué sirve |
|---|---|---|
| `spring.config.import` | `optional:file:.env[.properties]` | Carga las variables del `.env` |
| `spring.datasource.url` | `${DB_URL}` | URL de conexión a PostgreSQL |
| `spring.datasource.username` | `${DB_USERNAME}` | Usuario de la base de datos |
| `spring.datasource.password` | `${DB_PASSWORD}` | Contraseña de la base de datos |
| `spring.jpa.hibernate.ddl-auto` | `update` | Qué hace Hibernate con las tablas al arrancar (ver Paso 4) |
| `spring.jpa.show-sql` | `true` | Muestra en la consola el SQL que se ejecuta |

En lugar del archivo `.env`, también puedes definir `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` como variables de entorno del sistema.

---

## Limitaciones conocidas

Están pendientes de resolver antes de llevar el servicio a producción:

- **Sin autenticación:** todos los endpoints son públicos.
- **CORS abierto a cualquier origen (`*`):** en producción conviene limitarlo al dominio del frontend.
- **Sin validación con `@Valid`:** los campos obligatorios los comprueba la base de datos (la API responde `400`), pero se aceptan, por ejemplo, precios negativos.
- **Sin paginación:** `GET /api/productos` devuelve todos los registros de una vez.
- **La API expone la entidad directamente:** recibe y devuelve el objeto de la base de datos en lugar de DTOs.
- **Opciones de desarrollo:** `ddl-auto=update` y `show-sql=true` no se recomiendan en producción.

package backend.de.pruebas.exception;

import java.time.LocalDateTime;

/**
 * Formato JSON comun para todas las respuestas de error de la API.
 *
 * Ejemplo:
 * {
 *   "fecha": "2026-12-06T18:30:00",
 *   "status": 404,
 *   "error": "Not Found",
 *   "mensaje": "Producto no encontrado con id: 99",
 *   "ruta": "/api/productos/99"
 * }
 *
 * Es un "record": clase inmutable cuyos campos, constructor y getters
 * genera Java automaticamente.
 */
public record ErrorResponse(
        LocalDateTime fecha,  // Momento en que ocurrio el error
        int status,           // Codigo HTTP (400, 404, 500...)
        String error,         // Nombre del codigo HTTP
        String mensaje,       // Explicacion para el cliente
        String ruta           // URL que se llamo
) {
}

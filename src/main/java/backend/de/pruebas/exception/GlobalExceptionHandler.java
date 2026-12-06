package backend.de.pruebas.exception;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Manejador global de excepciones.
 *
 * @RestControllerAdvice intercepta las excepciones que se lanzan en
 * cualquier controller. Cada metodo @ExceptionHandler atiende un tipo de
 * excepcion y devuelve un ErrorResponse en JSON con el codigo HTTP adecuado.
 *
 * Ventaja: los controllers y servicios solo lanzan la excepcion; la forma de
 * responder al cliente se decide en un unico lugar.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 404: el producto pedido no existe. */
    @ExceptionHandler(ProductoNotFoundException.class)
    public ResponseEntity<ErrorResponse> productoNoEncontrado(ProductoNotFoundException ex, HttpServletRequest request) {
        return construir(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    /** 400: el cuerpo no es un JSON valido o un campo trae un tipo incorrecto (ej. "precio": "abc"). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> jsonInvalido(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return construir(HttpStatus.BAD_REQUEST, "El cuerpo de la peticion no es un JSON valido o tiene tipos incorrectos", request);
    }

    /** 400: un parametro de la URL tiene un tipo incorrecto (ej. /api/productos/abc). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> parametroInvalido(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String mensaje = "El parametro '" + ex.getName() + "' tiene un valor invalido: " + ex.getValue();
        return construir(HttpStatus.BAD_REQUEST, mensaje, request);
    }

    /** 400: la base de datos rechazo los datos (ej. falta "nombre" o "precio", que son obligatorios). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> datosInvalidos(DataIntegrityViolationException ex, HttpServletRequest request) {
        return construir(HttpStatus.BAD_REQUEST, "Datos invalidos: revisa que 'nombre' y 'precio' esten presentes y que los textos no excedan su largo maximo", request);
    }

    /** 405: el metodo HTTP no esta permitido en esa ruta (ej. DELETE /api/productos). */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> metodoNoPermitido(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        return construir(HttpStatus.METHOD_NOT_ALLOWED, "Metodo " + ex.getMethod() + " no permitido en esta ruta", request);
    }

    /** 404: la ruta no existe (ej. /api/productoss). */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> rutaNoEncontrada(NoResourceFoundException ex, HttpServletRequest request) {
        return construir(HttpStatus.NOT_FOUND, "La ruta solicitada no existe", request);
    }

    /**
     * 500: cualquier otro error no previsto.
     * Se registra el detalle completo en el log del servidor, pero al cliente
     * solo se le envia un mensaje generico para no exponer informacion interna.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> errorGeneral(Exception ex, HttpServletRequest request) {
        log.error("Error no controlado en {}", request.getRequestURI(), ex);
        return construir(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrio un error interno en el servidor", request);
    }

    /** Arma la respuesta de error con el formato comun. */
    private ResponseEntity<ErrorResponse> construir(HttpStatus status, String mensaje, HttpServletRequest request) {
        ErrorResponse body = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                mensaje,
                request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }
}

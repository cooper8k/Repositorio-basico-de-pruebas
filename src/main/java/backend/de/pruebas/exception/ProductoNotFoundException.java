package backend.de.pruebas.exception;

/**
 * Excepcion propia que se lanza cuando se busca un producto que no existe.
 *
 * Extiende RuntimeException (excepcion "no comprobada"), asi no hace falta
 * declararla con "throws" en cada metodo. GlobalExceptionHandler la captura
 * y la convierte en una respuesta 404 Not Found.
 */
public class ProductoNotFoundException extends RuntimeException {

    public ProductoNotFoundException(Long id) {
        super("Producto no encontrado con id: " + id);
    }
}

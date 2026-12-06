package backend.de.pruebas.service;

import backend.de.pruebas.model.Producto;
import backend.de.pruebas.repository.ProductoRepository;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

/**
 * Capa de logica de negocio de Producto.
 *
 * El controller llama a este servicio, y el servicio usa el repositorio para
 * leer o escribir en la base de datos. Aqui van las reglas del negocio
 * (por ejemplo, que hacer si un producto no existe).
 */
@Service                    // Registra la clase como servicio de Spring
@RequiredArgsConstructor    // Lombok: crea el constructor que recibe los campos "final" (inyeccion de dependencias)
public class ProductoService {

    // Spring inyecta automaticamente la implementacion del repositorio
    private final ProductoRepository repository;

    /** Devuelve todos los productos de la tabla. */
    public List<Producto> listar() {
        return repository.findAll();
    }

    /**
     * Busca un producto por su id.
     * Si no existe lanza una excepcion que Spring convierte en una respuesta 404 Not Found.
     */
    public Producto obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado: " + id));
    }

    /**
     * Guarda un producto nuevo.
     * Se fuerza el id a null para que siempre se inserte uno nuevo y el
     * cliente no pueda sobrescribir un producto existente enviando un id.
     */
    public Producto crear(Producto producto) {
        producto.setId(null);
        return repository.save(producto);
    }

    /**
     * Actualiza un producto existente.
     * Primero lo busca (404 si no existe) y luego copia solo los campos
     * editables; el id nunca cambia.
     */
    public Producto actualizar(Long id, Producto datos) {
        Producto producto = obtener(id);
        producto.setNombre(datos.getNombre());
        producto.setDescripcion(datos.getDescripcion());
        producto.setPrecio(datos.getPrecio());
        return repository.save(producto);
    }

    /** Elimina un producto por su id (404 si no existe). */
    public void eliminar(Long id) {
        repository.delete(obtener(id));
    }
}

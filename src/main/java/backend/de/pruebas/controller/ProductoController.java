package backend.de.pruebas.controller;

import backend.de.pruebas.model.Producto;
import backend.de.pruebas.service.ProductoService;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

/**
 * Controlador REST de Producto: expone la API HTTP del CRUD.
 *
 * Recibe las peticiones, delega el trabajo en ProductoService y construye la
 * respuesta con ResponseEntity, que permite controlar el codigo HTTP, las
 * cabeceras y el cuerpo (JSON) que se devuelve al cliente.
 */
// CORS: permite que un frontend alojado en otro dominio o puerto (ej. React en
// localhost:5173) llame a esta API desde el navegador. "*" acepta cualquier origen;
// en produccion conviene poner solo el dominio real del frontend.
@CrossOrigin(origins = "*")
@RestController // Los metodos devuelven datos (JSON), no vistas HTML
@RequestMapping("/api/productos") // Ruta base de todos los endpoints de esta clase
@RequiredArgsConstructor // Lombok: inyecta el servicio por constructor
public class ProductoController {

    private final ProductoService service;

    /** LEER todos. GET /api/productos -> 200 OK con la lista de productos. */
    @GetMapping
    public ResponseEntity<List<Producto>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    /**
     * LEER uno. GET /api/productos/{id} -> 200 OK con el producto,
     * o 404 Not Found si no existe.
     * 
     * @PathVariable toma el {id} de la URL.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    /**
     * CREAR. POST /api/productos -> 201 Created con el producto creado.
     * 
     * @RequestBody convierte el JSON del cuerpo de la peticion en un Producto.
     *              La cabecera Location indica la URL del nuevo recurso.
     */
    @PostMapping
    public ResponseEntity<Producto> crear(@RequestBody Producto producto) {
        Producto creado = service.crear(producto);
        return ResponseEntity
                .created(URI.create("/api/productos/" + creado.getId()))
                .body(creado);
    }

    /**
     * EDITAR. PUT /api/productos/{id} -> 200 OK con el producto actualizado,
     * o 404 Not Found si no existe.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Producto> actualizar(@PathVariable Long id, @RequestBody Producto producto) {
        return ResponseEntity.ok(service.actualizar(id, producto));
    }

    /**
     * ELIMINAR. DELETE /api/productos/{id} -> 204 No Content (sin cuerpo),
     * o 404 Not Found si no existe.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

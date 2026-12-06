package backend.de.pruebas.repository;

import backend.de.pruebas.model.Producto;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Capa de acceso a datos de Producto.
 *
 * Al extender JpaRepository<Producto, Long> (entidad, tipo de su id),
 * Spring Data genera la implementacion automaticamente en tiempo de ejecucion.
 * No hace falta escribir SQL para las operaciones basicas:
 *
 *   findAll()      -> SELECT * FROM productos
 *   findById(id)   -> SELECT ... WHERE id_producto = ?
 *   save(p)        -> INSERT (si no tiene id) o UPDATE (si ya existe)
 *   delete(p)      -> DELETE FROM productos WHERE id_producto = ?
 *
 * Todas las consultas son parametrizadas, lo que evita la inyeccion SQL.
 */
public interface ProductoRepository extends JpaRepository<Producto, Long> {
}

package backend.de.pruebas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad que representa un producto.
 *
 * Cada objeto Producto corresponde a una fila de la tabla "productos" en
 * PostgreSQL. Hibernate (JPA) se encarga de convertir entre objetos Java y
 * filas de la tabla.
 *
 * Esta misma clase se usa como JSON de entrada y salida de la API.
 */
@Entity                      // Marca la clase como entidad persistente (tabla)
@Table(name = "productos")   // Nombre de la tabla en la base de datos
@Data                        // Lombok: genera getters, setters, equals, hashCode y toString
@NoArgsConstructor           // Lombok: constructor vacio (obligatorio para JPA)
@AllArgsConstructor          // Lombok: constructor con todos los campos
public class Producto {

    /** Clave primaria. La base de datos genera el valor automaticamente (autoincremental). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Long id;

    /** Nombre del producto. Obligatorio, maximo 100 caracteres. */
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    /** Descripcion opcional, maximo 255 caracteres. */
    @Column(name = "descripcion", length = 255)
    private String descripcion;

    /** Precio del producto. Obligatorio. */
    @Column(name = "precio", nullable = false)
    private Double precio;
}

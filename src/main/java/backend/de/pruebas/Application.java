package backend.de.pruebas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del microservicio.
 *
 * @SpringBootApplication activa la configuracion automatica de Spring Boot y
 * escanea este paquete y sus subpaquetes (config, controller, model,
 * repository, service) para registrar todas las clases anotadas.
 */
@SpringBootApplication
public class Application {

	public static void main(String[] args) {
		// Arranca el servidor web embebido (puerto 8080 por defecto)
		SpringApplication.run(Application.class, args);
	}

}

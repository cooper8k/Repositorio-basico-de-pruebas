package backend.de.pruebas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuracion de Spring Security.
 *
 * Por defecto, al tener spring-boot-starter-security, Spring bloquea todas
 * las peticiones y pide usuario/contrasena. Esta clase reemplaza ese
 * comportamiento.
 *
 * ATENCION: proyecto de pruebas. Se permite todo sin autenticacion.
 * No usar asi en produccion (habria que exigir JWT, OAuth2, etc.).
 */
@Configuration  // Clase de configuracion: Spring ejecuta sus metodos @Bean al arrancar
public class SecurityConfig {

    /** Define la cadena de filtros de seguridad que se aplica a cada peticion HTTP. */
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF desactivado: protege formularios web con sesion; en una API REST
                // llamada desde Postman o un frontend bloquearia los POST/PUT/DELETE.
                .csrf(csrf -> csrf.disable())
                // Cualquier peticion se permite sin login
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}

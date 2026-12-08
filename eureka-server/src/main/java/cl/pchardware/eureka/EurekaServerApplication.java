package cl.pchardware.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Servidor de descubrimiento de servicios (Netflix Eureka).
 * El API Gateway y los 5 microservicios se registran aquí con su nombre lógico
 * (spring.application.name) y se ubican entre sí por ese nombre, sin URLs fijas.
 * Panel de administración: http://localhost:8761
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}

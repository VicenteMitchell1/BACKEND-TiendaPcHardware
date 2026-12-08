package cl.pchardware.categoria.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
public class WebClientConfig {

    /**
     * Cliente HTTP hacia otros microservicios: añade siempre la clave interna.
     * {@code @LoadBalanced}: las URLs usan el nombre lógico del servicio (http://producto-service)
     * y Spring Cloud LoadBalancer elige una instancia registrada en Eureka.
     */
    @Bean
    @LoadBalanced
    public RestTemplate restTemplate(RestTemplateBuilder builder, @Value("${internal.api-key:}") String internalApiKey) {
        return builder
                .setConnectTimeout(Duration.ofSeconds(3))
                .setReadTimeout(Duration.ofSeconds(10))
                .additionalInterceptors((request, body, execution) -> {
                    request.getHeaders().set(InternalApiKeyFilter.HEADER, internalApiKey);
                    try {
                        return execution.execute(request, body);
                    } catch (IllegalStateException e) {
                        // Sin instancias en Eureka (servicio caído o aún no registrado): se trata igual que
                        // una conexión rechazada, para responder 503 y ejecutar las compensaciones.
                        throw new ResourceAccessException("Servicio no disponible en Eureka: " + e.getMessage());
                    }
                })
                .build();
    }
}

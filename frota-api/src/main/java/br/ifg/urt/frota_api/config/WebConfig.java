package br.ifg.urt.frota_api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS: libera front-ends rodando no navegador a chamar a API.
 * <p>
 * O "flutter run -d chrome" sobe o app em http://localhost:PORTA com uma porta aleatória
 * a cada execução, por isso usamos allowedOriginPatterns com curinga na porta.
 * Apps de Windows/Android/iOS não usam CORS (isso só existe no navegador).
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.cors.origens:http://localhost:*,http://127.0.0.1:*}")
    private String[] origens;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns(origens)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("Location");
    }
}

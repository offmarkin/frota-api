package br.ifg.urt.frota_api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** CORS: libera o front-end (React, Angular, app mobile em dev) a chamar a API. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.cors.origens:http://localhost:3000,http://localhost:5173,http://localhost:4200}")
    private String[] origens;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(origens)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS");
    }
}

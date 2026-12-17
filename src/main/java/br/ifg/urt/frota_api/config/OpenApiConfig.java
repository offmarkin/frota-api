package br.ifg.urt.frota_api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI frotaOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Frota API")
                .version("v1")
                .description("API REST para controle de frotas: veículos, motoristas, abastecimentos, "
                        + "manutenções, documentos e dashboard de custos."));
    }
}

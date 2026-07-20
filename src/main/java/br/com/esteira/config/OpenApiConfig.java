package br.com.esteira.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI esteiraOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Esteira API")
                .version("v1")
                .description("Acompanhamento de processos de desenvolvimento (projetos, board, tarefas, métricas)")
                .license(new License().name("Proprietary")));
    }
}

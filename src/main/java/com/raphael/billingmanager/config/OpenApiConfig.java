package com.raphael.billingmanager.config;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                // 1. Configurações Gerais (Título, Descrição, Versão)
                .info(new Info()
                        .title("Billing Manager API")
                        .description("API for managing invoices and Pix payments")
                        .version("v1"))

                // 2. Adiciona o botão de "Authorize" globalmente
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))

                // 3. Define que a segurança é via Token JWT
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        ));
    }
}


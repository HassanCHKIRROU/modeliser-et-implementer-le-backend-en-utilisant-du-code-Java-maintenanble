package com.chatop.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


/**
 * Configuration de Swagger pour la documentation interactive de l'API.
 * Cette classe configure l'interface Swagger UI qui permet de visualiser et tester tous les endpoints de l'API.
 *  Elle est accessible à l'adresse :
 * "http://localhost:8080/swagger-ui/index.html"
 */

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
    	
        return new OpenAPI()
        		
            .info(new Info()
                .title("API Chatop")
                .version("1.0")
                .description("API de location immobilière"))
            
            .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
            
            .components(new Components()
            		
                .addSecuritySchemes("bearerAuth",
                    new SecurityScheme()
                    
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
    }
}
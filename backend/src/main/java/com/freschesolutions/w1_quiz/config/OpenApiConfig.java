package com.freschesolutions.w1_quiz.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

/**
 * OpenAPI configuration for the application.
 * Sets the title shown in the Swagger UI.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Creates the OpenAPI definition with the application's display name as its title.
     *
     * @return the OpenAPI definition
     */
    @Bean
    public OpenAPI openApi() {
        return new OpenAPI().info(new Info().title("W1_QUIZ API").version("v1"));
    }
}

package com.hct.competency.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI competencyOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Competency API")
                .version("1.0.0")
                .description("TRACK 3 | TSW | Software Web Workshop - CRUD with soft delete/restore, "
                        + "CSV/Excel import and PDF/Excel export for Competencies."));
    }
}

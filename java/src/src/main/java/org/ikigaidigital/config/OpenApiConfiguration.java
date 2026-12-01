package org.ikigaidigital.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

/** Supplies API-level metadata shown in Swagger UI and the OpenAPI document. */
@Configuration
public class OpenApiConfiguration {
    @Bean
    OpenAPI timeDepositOpenApi() {
        return new OpenAPI().info(new Info()
            .title("Time Deposit API")
            .version("1.0.0")
            .description("REST API for reading time deposits and applying monthly interest. "
                + "The GET operation is paginated. Balance updates are idempotent per UTC calendar month."));
    }
}

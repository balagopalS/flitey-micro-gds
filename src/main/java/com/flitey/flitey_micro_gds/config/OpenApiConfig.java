package com.flitey.flitey_micro_gds.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI fliteyOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Flitey Micro GDS API")
                        .version("v1")
                        .description("Airline reservation and distribution platform"));
    }
}

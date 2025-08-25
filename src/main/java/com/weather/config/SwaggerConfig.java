package com.weather.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
    
    @Bean
    public OpenAPI weatherApiOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Weather Information API")
                        .description("REST API for retrieving weather information by pincode")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Weather API Team")
                                .email("support@weatherapi.com")));
    }
}
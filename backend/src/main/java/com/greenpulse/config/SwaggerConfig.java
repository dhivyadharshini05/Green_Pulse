package com.greenpulse.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI greenPulseOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("GreenPulse API")
                        .description("Environmental Analytics Platform for Tamil Nadu - NDVI vegetation monitoring and analysis")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("GreenPulse Team")
                                .email("info@greenpulse.in"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")));
    }
}

package com.masprog.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAIConfig {
    @Bean
    OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Wallet")
                        .version("v1")
                        .description("Aplicação para gestão financeira familiar")
                        .termsOfService("https://www.linkedin.com/company/106536069/admin/dashboard/")
                        .license(new License().name("Apache 2.0")
                                .url("https://www.linkedin.com/in/mauro-manuel-8606312b5/")));
    }
}

package com.nttdata.ems.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Employee Management System (EMS) REST API")
                        .version("1.0.0")
                        .description("Enterprise RESTful API for managing company departments and employees. " +
                                "Specially crafted as a junior backend developer portfolio piece for NTT DATA.")
                        .contact(new Contact()
                                .name("NTT DATA Recruitment Candidate")
                                .email("candidate@nttdata.example.com")
                                .url("https://www.nttdata.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")));
    }
}

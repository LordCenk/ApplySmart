package com.shashank.jobautomation.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI applySmartOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("ApplySmart API Documentation")
                .description("REST API documentation for ApplySmart: AI-Powered Job Search Automation, Resume Parsing, and Application Pipeline Tracking.")
                .version("1.0.0")
                .contact(new Contact()
                    .name("ApplySmart Engineering")
                    .email("support@applysmart.com"))
                .license(new License()
                    .name("Apache 2.0")
                    .url("https://www.apache.org/licenses/LICENSE-2.0.html")));
    }
}

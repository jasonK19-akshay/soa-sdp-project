package com.klef.ms.sdp.configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class SwaggerConfig {

	@Bean
	public OpenAPI customOpenAPI() {

		return new OpenAPI()
				.info(new Info()
						.title("Content Service API")
						.version("1.0")
						.description("ScholarSphere Digital Knowledge Platform - Content Service API")
						.contact(new Contact()
								.name("ScholarSphere")
								.email("demo@example.com")));
	}
}
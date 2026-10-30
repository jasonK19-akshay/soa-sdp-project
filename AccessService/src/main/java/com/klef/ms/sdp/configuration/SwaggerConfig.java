package com.klef.ms.sdp.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class SwaggerConfig
{
    @Bean
    public OpenAPI accessServiceOpenAPI()
    {
        return new OpenAPI()
                .info(new Info()
                        .title("Access Service API")
                        .description(
                                "APIs for managing user access "
                                + "and permissions.")
                        .version("1.0"));
    }
}
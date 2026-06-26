package com.restingcursor.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

	@Bean
	public OpenAPI restingCursorOpenAPI() {
		return new OpenAPI()
				.info(new Info()
						.title("RestingCursor Tiny URL API")
						.description("Create short links, look them up, and redirect to the original URL.")
						.version("1.0.0")
						.contact(new Contact().name("RestingCursor")));
	}

}

package com.restingcursor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Schema(description = "A shortened URL and its metadata")
public class UrlResponse {

	@Schema(description = "The original long URL", example = "https://example.com/long/path")
	private String originalUrl;

	@Schema(description = "The full shortened URL", example = "http://localhost:8080/t/a1B2c3")
	private String tinyUrl;

	@Schema(description = "The short code used in the tiny URL path", example = "a1B2c3")
	private String tinyCode;

}

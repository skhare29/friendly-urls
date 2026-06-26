package com.restingcursor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Request body for creating a tiny URL")
public class CreateUrlRequest {

	@Schema(description = "The full URL to shorten", example = "https://example.com/long/path", requiredMode = Schema.RequiredMode.REQUIRED)
	private String originalUrl;

}

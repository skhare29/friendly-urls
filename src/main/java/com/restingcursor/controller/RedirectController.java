package com.restingcursor.controller;

import com.restingcursor.service.TinyUrlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Redirect", description = "Resolve a tiny code and redirect to the original URL")
@RestController
public class RedirectController {

	private final TinyUrlService tinyUrlService;

	public RedirectController(TinyUrlService tinyUrlService) {
		this.tinyUrlService = tinyUrlService;
	}

	@Operation(summary = "Redirect to original URL", description = "Resolves a tiny code and returns an HTTP 302 redirect to the original URL.")
	@ApiResponses({
			@ApiResponse(responseCode = "302", description = "Redirect to the original URL"),
			@ApiResponse(responseCode = "404", description = "Unknown tiny code")
	})
	@GetMapping("/t/{code}")
	public ResponseEntity<Void> redirect(
			@Parameter(description = "The short code from the tiny URL", example = "a1B2c3")
			@PathVariable String code) {
		String originalUrl = tinyUrlService.resolveOriginalUrl(code);
		return ResponseEntity.status(HttpStatus.FOUND)
				.header(HttpHeaders.LOCATION, originalUrl)
				.build();
	}

}

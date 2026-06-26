package com.restingcursor.controller;

import com.restingcursor.dto.CreateUrlRequest;
import com.restingcursor.dto.UrlResponse;
import com.restingcursor.service.TinyUrlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "URLs", description = "Create and look up shortened URLs")
@RestController
@RequestMapping("/api/urls")
public class UrlController {

	private final TinyUrlService tinyUrlService;

	public UrlController(TinyUrlService tinyUrlService) {
		this.tinyUrlService = tinyUrlService;
	}

	@Operation(summary = "Create a tiny URL", description = "Shortens a long URL. Returns the existing mapping if the URL was already shortened.")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Tiny URL created or returned",
					content = @Content(schema = @Schema(implementation = UrlResponse.class))),
			@ApiResponse(responseCode = "400", description = "Invalid or missing original URL")
	})
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public UrlResponse createTinyUrl(@RequestBody CreateUrlRequest request) {
		return tinyUrlService.createTinyUrl(request.getOriginalUrl());
	}

	@Operation(summary = "Look up a tiny URL", description = "Finds the shortened URL for a given original URL.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Mapping found",
					content = @Content(schema = @Schema(implementation = UrlResponse.class))),
			@ApiResponse(responseCode = "400", description = "Invalid or missing original URL"),
			@ApiResponse(responseCode = "404", description = "No mapping exists for the original URL")
	})
	@GetMapping
	public UrlResponse getTinyUrl(
			@Parameter(description = "The full original URL to look up", example = "https://example.com/long/path")
			@RequestParam String originalUrl) {
		return tinyUrlService.getByOriginalUrl(originalUrl);
	}

}

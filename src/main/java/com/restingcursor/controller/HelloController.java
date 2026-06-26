package com.restingcursor.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Health", description = "Simple health and sanity check endpoints")
@RestController
@RequestMapping("/api")
public class HelloController {

	@Operation(summary = "Hello", description = "Returns a greeting to verify the API is running.")
	@ApiResponse(responseCode = "200", description = "Greeting message")
	@GetMapping("/hello")
	public String hello() {
		return "Hello from RestingCursor!";
	}

}

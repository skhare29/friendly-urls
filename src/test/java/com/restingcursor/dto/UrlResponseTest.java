package com.restingcursor.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UrlResponseTest {

	@Test
	void constructor_setsAllFields() {
		String originalUrl = "https://example.com/long/path";
		String tinyUrl = "http://localhost:8080/t/abc123";
		String tinyCode = "abc123";

		UrlResponse response = new UrlResponse(originalUrl, tinyUrl, tinyCode);

		assertEquals(originalUrl, response.getOriginalUrl());
		assertEquals(tinyUrl, response.getTinyUrl());
		assertEquals(tinyCode, response.getTinyCode());
	}

	@Test
	void getter_originalUrl() {
		String originalUrl = "https://example.com";
		UrlResponse response = new UrlResponse(originalUrl, "tiny", "code");

		assertEquals(originalUrl, response.getOriginalUrl());
	}

	@Test
	void getter_tinyUrl() {
		String tinyUrl = "http://localhost:8080/t/abc";
		UrlResponse response = new UrlResponse("original", tinyUrl, "abc");

		assertEquals(tinyUrl, response.getTinyUrl());
	}

	@Test
	void getter_tinyCode() {
		String tinyCode = "xyz123";
		UrlResponse response = new UrlResponse("original", "tiny", tinyCode);

		assertEquals(tinyCode, response.getTinyCode());
	}

}

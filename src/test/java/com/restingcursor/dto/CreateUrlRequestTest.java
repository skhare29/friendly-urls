package com.restingcursor.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CreateUrlRequestTest {

	@Test
	void defaultConstructor_createsRequest() {
		CreateUrlRequest request = new CreateUrlRequest();

		assertNull(request.getOriginalUrl());
	}

	@Test
	void setter_setsOriginalUrl() {
		CreateUrlRequest request = new CreateUrlRequest();
		String url = "https://example.com";

		request.setOriginalUrl(url);

		assertEquals(url, request.getOriginalUrl());
	}

	@Test
	void getter_returnsOriginalUrl() {
		CreateUrlRequest request = new CreateUrlRequest();
		String url = "https://example.com/path";

		request.setOriginalUrl(url);
		String result = request.getOriginalUrl();

		assertEquals(url, result);
	}

}

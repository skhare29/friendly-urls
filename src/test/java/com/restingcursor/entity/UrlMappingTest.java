package com.restingcursor.entity;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class UrlMappingTest {

	@Test
	void noArgsConstructor_createsUrlMapping() {
		UrlMapping mapping = new UrlMapping();

		assertNotNull(mapping);
		assertNotNull(mapping.getCreatedAt());
	}

	@Test
	void argsConstructor_setsOriginalUrlAndTinyCode() {
		String originalUrl = "https://example.com";
		String tinyCode = "abc123";

		UrlMapping mapping = new UrlMapping(originalUrl, tinyCode);

		assertEquals(originalUrl, mapping.getOriginalUrl());
		assertEquals(tinyCode, mapping.getTinyCode());
	}

	@Test
	void setter_updates_originalUrl() {
		UrlMapping mapping = new UrlMapping("https://example.com", "abc");
		String newUrl = "https://example.org";

		mapping.setOriginalUrl(newUrl);

		assertEquals(newUrl, mapping.getOriginalUrl());
	}

	@Test
	void setter_updates_tinyCode() {
		UrlMapping mapping = new UrlMapping("https://example.com", "abc");
		String newCode = "xyz";

		mapping.setTinyCode(newCode);

		assertEquals(newCode, mapping.getTinyCode());
	}

	@Test
	void setter_updates_id() {
		UrlMapping mapping = new UrlMapping("https://example.com", "abc");
		long id = 42L;

		mapping.setId(id);

		assertEquals(id, mapping.getId());
	}

	@Test
	void setter_updates_createdAt() {
		UrlMapping mapping = new UrlMapping("https://example.com", "abc");
		Instant now = Instant.now();

		mapping.setCreatedAt(now);

		assertEquals(now, mapping.getCreatedAt());
	}

	@Test
	void getter_createdAt_defaultsToCurrentTime() {
		UrlMapping mapping = new UrlMapping("https://example.com", "abc");
		Instant createdAt = mapping.getCreatedAt();

		assertNotNull(createdAt);
		assertEquals(createdAt, mapping.getCreatedAt());
	}

}

package com.restingcursor.service;

import com.restingcursor.dto.UrlResponse;
import com.restingcursor.entity.UrlMapping;
import com.restingcursor.exception.InvalidUrlException;
import com.restingcursor.exception.UrlNotFoundException;
import com.restingcursor.repository.UrlMappingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TinyUrlServiceTest {

	@Mock
	private UrlMappingRepository repository;

	private TinyUrlService service;
	private final String baseUrl = "http://localhost:8080";

	@BeforeEach
	void setUp() {
		service = new TinyUrlService(repository, baseUrl);
	}

	@Test
	void createTinyUrl_validUrl_returnsTinyUrl() {
		String originalUrl = "https://example.com/long/path";
		UrlMapping mapping = new UrlMapping(originalUrl, "temp");
		mapping.setId(1L);
		mapping.setTinyCode("1");

		when(repository.findByOriginalUrl(originalUrl)).thenReturn(Optional.empty());
		when(repository.saveAndFlush(any())).thenReturn(mapping);
		when(repository.save(any())).thenReturn(mapping);

		UrlResponse response = service.createTinyUrl(originalUrl);

		assertNotNull(response);
		assertEquals(originalUrl, response.getOriginalUrl());
		assertEquals("1", response.getTinyCode());
		assertEquals(baseUrl + "/t/1", response.getTinyUrl());
		verify(repository, times(1)).saveAndFlush(any());
	}

	@Test
	void createTinyUrl_duplicateUrl_returnsExistingMapping() {
		String originalUrl = "https://example.com/duplicate";
		UrlMapping existingMapping = new UrlMapping(originalUrl, "abc123");
		existingMapping.setId(42L);

		when(repository.findByOriginalUrl(originalUrl)).thenReturn(Optional.of(existingMapping));

		UrlResponse response = service.createTinyUrl(originalUrl);

		assertNotNull(response);
		assertEquals(originalUrl, response.getOriginalUrl());
		assertEquals("abc123", response.getTinyCode());
		assertEquals(baseUrl + "/t/abc123", response.getTinyUrl());
		verify(repository, never()).saveAndFlush(any());
	}

	@Test
	void createTinyUrl_nullUrl_throwsInvalidUrlException() {
		assertThrows(InvalidUrlException.class, () -> service.createTinyUrl(null));
		verify(repository, never()).saveAndFlush(any());
	}

	@Test
	void createTinyUrl_blankUrl_throwsInvalidUrlException() {
		assertThrows(InvalidUrlException.class, () -> service.createTinyUrl("   "));
		verify(repository, never()).saveAndFlush(any());
	}

	@Test
	void createTinyUrl_noProtocol_throwsInvalidUrlException() {
		assertThrows(InvalidUrlException.class, () -> service.createTinyUrl("example.com"));
		verify(repository, never()).saveAndFlush(any());
	}

	@Test
	void createTinyUrl_ftpProtocol_throwsInvalidUrlException() {
		assertThrows(InvalidUrlException.class, () -> service.createTinyUrl("ftp://example.com"));
		verify(repository, never()).saveAndFlush(any());
	}

	@Test
	void createTinyUrl_httpProtocol_returnsTinyUrl() {
		String originalUrl = "http://example.com";
		UrlMapping mapping = new UrlMapping(originalUrl, "temp");
		mapping.setId(1L);
		mapping.setTinyCode("1");

		when(repository.findByOriginalUrl(originalUrl)).thenReturn(Optional.empty());
		when(repository.saveAndFlush(any())).thenReturn(mapping);
		when(repository.save(any())).thenReturn(mapping);

		UrlResponse response = service.createTinyUrl(originalUrl);

		assertNotNull(response);
		assertEquals(originalUrl, response.getOriginalUrl());
	}

	@Test
	void getByOriginalUrl_existingUrl_returnsMapping() {
		String originalUrl = "https://example.com/test";
		UrlMapping mapping = new UrlMapping(originalUrl, "xyz");

		when(repository.findByOriginalUrl(originalUrl)).thenReturn(Optional.of(mapping));

		UrlResponse response = service.getByOriginalUrl(originalUrl);

		assertNotNull(response);
		assertEquals(originalUrl, response.getOriginalUrl());
		assertEquals("xyz", response.getTinyCode());
		assertEquals(baseUrl + "/t/xyz", response.getTinyUrl());
	}

	@Test
	void getByOriginalUrl_nonExistentUrl_throwsUrlNotFoundException() {
		String originalUrl = "https://example.com/missing";

		when(repository.findByOriginalUrl(originalUrl)).thenReturn(Optional.empty());

		assertThrows(UrlNotFoundException.class, () -> service.getByOriginalUrl(originalUrl));
	}

	@Test
	void getByOriginalUrl_nullUrl_throwsInvalidUrlException() {
		assertThrows(InvalidUrlException.class, () -> service.getByOriginalUrl(null));
		verify(repository, never()).findByOriginalUrl(anyString());
	}

	@Test
	void getByOriginalUrl_blankUrl_throwsInvalidUrlException() {
		assertThrows(InvalidUrlException.class, () -> service.getByOriginalUrl(""));
		verify(repository, never()).findByOriginalUrl(anyString());
	}

	@Test
	void resolveOriginalUrl_validCode_returnsOriginalUrl() {
		String tinyCode = "abc123";
		String originalUrl = "https://example.com/long/path";
		UrlMapping mapping = new UrlMapping(originalUrl, tinyCode);

		when(repository.findByTinyCode(tinyCode)).thenReturn(Optional.of(mapping));

		String result = service.resolveOriginalUrl(tinyCode);

		assertEquals(originalUrl, result);
	}

	@Test
	void resolveOriginalUrl_nonExistentCode_throwsUrlNotFoundException() {
		String tinyCode = "unknown";

		when(repository.findByTinyCode(tinyCode)).thenReturn(Optional.empty());

		assertThrows(UrlNotFoundException.class, () -> service.resolveOriginalUrl(tinyCode));
	}

	@Test
	void resolveOriginalUrl_nullCode_throwsUrlNotFoundException() {
		assertThrows(UrlNotFoundException.class, () -> service.resolveOriginalUrl(null));
		verify(repository, never()).findByTinyCode(anyString());
	}

	@Test
	void resolveOriginalUrl_blankCode_throwsUrlNotFoundException() {
		assertThrows(UrlNotFoundException.class, () -> service.resolveOriginalUrl("   "));
		verify(repository, never()).findByTinyCode(anyString());
	}

}

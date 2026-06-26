package com.restingcursor.controller;

import com.restingcursor.exception.UrlNotFoundException;
import com.restingcursor.service.TinyUrlService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RedirectControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private TinyUrlService tinyUrlService;

	@Test
	void redirect_validCode_returnsFound() throws Exception {
		String tinyCode = "abc123";
		String originalUrl = "https://example.com/original";

		when(tinyUrlService.resolveOriginalUrl(tinyCode)).thenReturn(originalUrl);

		mockMvc.perform(get("/t/" + tinyCode))
				.andExpect(status().isFound())
				.andExpect(header().string("Location", originalUrl));
	}

	@Test
	void redirect_unknownCode_returnsNotFound() throws Exception {
		String unknownCode = "unknown";

		when(tinyUrlService.resolveOriginalUrl(unknownCode))
				.thenThrow(new UrlNotFoundException("No original URL found for the provided tiny code"));

		mockMvc.perform(get("/t/" + unknownCode))
				.andExpect(status().isNotFound());
	}

	@Test
	void redirect_emptyCode_returnsNotFound() throws Exception {
		String emptyCode = "";

		when(tinyUrlService.resolveOriginalUrl(emptyCode))
				.thenThrow(new UrlNotFoundException("Tiny URL code is required"));

		mockMvc.perform(get("/t/" + emptyCode))
				.andExpect(status().isNotFound());
	}

}

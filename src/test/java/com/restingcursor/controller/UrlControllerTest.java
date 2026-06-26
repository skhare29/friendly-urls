package com.restingcursor.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.restingcursor.dto.CreateUrlRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UrlControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void createTinyUrl_returnsTinyUrl() throws Exception {
		CreateUrlRequest request = new CreateUrlRequest();
		request.setOriginalUrl("https://example.com/long/path");

		mockMvc.perform(post("/api/urls")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.originalUrl").value("https://example.com/long/path"))
				.andExpect(jsonPath("$.tinyUrl").value(startsWith("http://localhost:8080/t/")))
				.andExpect(jsonPath("$.tinyCode").exists());
	}

	@Test
	void createTinyUrl_duplicateReturnsSameTinyUrl() throws Exception {
		CreateUrlRequest request = new CreateUrlRequest();
		request.setOriginalUrl("https://example.com/duplicate");

		String firstResponse = mockMvc.perform(post("/api/urls")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();

		mockMvc.perform(post("/api/urls")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.tinyUrl").value(
						objectMapper.readTree(firstResponse).get("tinyUrl").asText()));
	}

	@Test
	void createTinyUrl_invalidUrl_returnsBadRequest() throws Exception {
		CreateUrlRequest request = new CreateUrlRequest();
		request.setOriginalUrl("not-a-valid-url");

		mockMvc.perform(post("/api/urls")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isBadRequest());
	}

	@Test
	void getTinyUrl_byOriginalUrl_returnsMapping() throws Exception {
		String originalUrl = "https://example.com/lookup";

		mockMvc.perform(post("/api/urls")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(createRequest(originalUrl))))
				.andExpect(status().isCreated());

		mockMvc.perform(get("/api/urls").param("originalUrl", originalUrl))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.originalUrl").value(originalUrl))
				.andExpect(jsonPath("$.tinyUrl").value(startsWith("http://localhost:8080/t/")));
	}

	@Test
	void getTinyUrl_unknownOriginalUrl_returnsNotFound() throws Exception {
		mockMvc.perform(get("/api/urls").param("originalUrl", "https://example.com/missing"))
				.andExpect(status().isNotFound());
	}

	@Test
	void redirect_validCode_redirectsToOriginalUrl() throws Exception {
		String originalUrl = "https://example.com/redirect";

		String response = mockMvc.perform(post("/api/urls")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(createRequest(originalUrl))))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();

		String tinyCode = objectMapper.readTree(response).get("tinyCode").asText();

		mockMvc.perform(get("/t/" + tinyCode))
				.andExpect(status().isFound())
				.andExpect(header().string("Location", originalUrl));
	}

	@Test
	void redirect_unknownCode_returnsNotFound() throws Exception {
		mockMvc.perform(get("/t/unknown"))
				.andExpect(status().isNotFound());
	}

	@Test
	void createTinyUrl_emptyUrl_returnsBadRequest() throws Exception {
		CreateUrlRequest request = new CreateUrlRequest();
		request.setOriginalUrl("");

		mockMvc.perform(post("/api/urls")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isBadRequest());
	}

	@Test
	void createTinyUrl_urlWithoutProtocol_returnsBadRequest() throws Exception {
		CreateUrlRequest request = new CreateUrlRequest();
		request.setOriginalUrl("example.com");

		mockMvc.perform(post("/api/urls")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isBadRequest());
	}

	@Test
	void createTinyUrl_httpProtocol_succeeds() throws Exception {
		CreateUrlRequest request = new CreateUrlRequest();
		request.setOriginalUrl("http://example.com");

		mockMvc.perform(post("/api/urls")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.originalUrl").value("http://example.com"))
				.andExpect(jsonPath("$.tinyUrl").value(startsWith("http://localhost:8080/t/")));
	}

	@Test
	void getTinyUrl_noParam_returnsBadRequest() throws Exception {
		mockMvc.perform(get("/api/urls"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void redirect_multipleValidCodes_redirectCorrectly() throws Exception {
		String originalUrl1 = "https://example.com/first";
		String originalUrl2 = "https://example.com/second";

		String response1 = mockMvc.perform(post("/api/urls")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(createRequest(originalUrl1))))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();

		String response2 = mockMvc.perform(post("/api/urls")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(createRequest(originalUrl2))))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();

		String tinyCode1 = objectMapper.readTree(response1).get("tinyCode").asText();
		String tinyCode2 = objectMapper.readTree(response2).get("tinyCode").asText();

		mockMvc.perform(get("/t/" + tinyCode1))
				.andExpect(status().isFound())
				.andExpect(header().string("Location", originalUrl1));

		mockMvc.perform(get("/t/" + tinyCode2))
				.andExpect(status().isFound())
				.andExpect(header().string("Location", originalUrl2));
	}

	@Test
	void createTinyUrl_longUrl_succeeds() throws Exception {
		String longUrl = "https://example.com/" + "a".repeat(1000);
		CreateUrlRequest request = new CreateUrlRequest();
		request.setOriginalUrl(longUrl);

		mockMvc.perform(post("/api/urls")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.originalUrl").value(longUrl))
				.andExpect(jsonPath("$.tinyCode").exists());
	}

	private CreateUrlRequest createRequest(String originalUrl) {
		CreateUrlRequest request = new CreateUrlRequest();
		request.setOriginalUrl(originalUrl);
		return request;
	}

}

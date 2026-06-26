package com.restingcursor.service;

import com.restingcursor.dto.UrlResponse;
import com.restingcursor.entity.UrlMapping;
import com.restingcursor.exception.InvalidUrlException;
import com.restingcursor.exception.UrlNotFoundException;
import com.restingcursor.repository.UrlMappingRepository;
import com.restingcursor.util.Base62;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TinyUrlService {

	private final UrlMappingRepository urlMappingRepository;
	private final String baseUrl;

	public TinyUrlService(
			UrlMappingRepository urlMappingRepository,
			@Value("${app.base-url}") String baseUrl) {
		this.urlMappingRepository = urlMappingRepository;
		this.baseUrl = baseUrl;
	}

	@Transactional
	public UrlResponse createTinyUrl(String originalUrl) {
		validateOriginalUrl(originalUrl);

		return urlMappingRepository.findByOriginalUrl(originalUrl)
				.map(this::toResponse)
				.orElseGet(() -> toResponse(createNewMapping(originalUrl)));
	}

	public UrlResponse getByOriginalUrl(String originalUrl) {
		validateOriginalUrl(originalUrl);

		return urlMappingRepository.findByOriginalUrl(originalUrl)
				.map(this::toResponse)
				.orElseThrow(() -> new UrlNotFoundException("No tiny URL found for the provided original URL"));
	}

	public String resolveOriginalUrl(String tinyCode) {
		if (tinyCode == null || tinyCode.isBlank()) {
			throw new UrlNotFoundException("Tiny URL code is required");
		}

		return urlMappingRepository.findByTinyCode(tinyCode)
				.map(UrlMapping::getOriginalUrl)
				.orElseThrow(() -> new UrlNotFoundException("No original URL found for the provided tiny code"));
	}

	private UrlMapping createNewMapping(String originalUrl) {
		UrlMapping mapping = new UrlMapping(originalUrl, Base62.encode(System.nanoTime()));
		mapping = urlMappingRepository.saveAndFlush(mapping);

		String tinyCode = Base62.encode(mapping.getId());
		mapping.setTinyCode(tinyCode);
		mapping = urlMappingRepository.save(mapping);

		return mapping;
	}

	private UrlResponse toResponse(UrlMapping mapping) {
		return new UrlResponse(
				mapping.getOriginalUrl(),
				baseUrl + "/t/" + mapping.getTinyCode(),
				mapping.getTinyCode());
	}

	private void validateOriginalUrl(String originalUrl) {
		if (originalUrl == null || originalUrl.isBlank()) {
			throw new InvalidUrlException("Original URL is required");
		}
		if (!originalUrl.startsWith("http://") && !originalUrl.startsWith("https://")) {
			throw new InvalidUrlException("Original URL must start with http:// or https://");
		}
	}

}

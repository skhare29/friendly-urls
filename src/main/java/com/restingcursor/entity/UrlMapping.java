package com.restingcursor.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "url_mapping")
@Getter
@Setter
@NoArgsConstructor
public class UrlMapping {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "original_url", nullable = false, length = 2048)
	private String originalUrl;

	@Column(name = "tiny_code", nullable = false, length = 16)
	private String tinyCode;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

	public UrlMapping(String originalUrl, String tinyCode) {
		this.originalUrl = originalUrl;
		this.tinyCode = tinyCode;
	}

}

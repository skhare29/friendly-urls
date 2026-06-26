package com.restingcursor.repository;

import com.restingcursor.entity.UrlMapping;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UrlMappingRepository extends JpaRepository<UrlMapping, Long> {

	Optional<UrlMapping> findByOriginalUrl(String originalUrl);

	Optional<UrlMapping> findByTinyCode(String tinyCode);

	boolean existsByOriginalUrl(String originalUrl);

}

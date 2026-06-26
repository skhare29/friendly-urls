package com.restingcursor.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class UrlNotFoundExceptionTest {

	@Test
	void constructor_setsMessage() {
		String message = "URL not found";

		UrlNotFoundException exception = new UrlNotFoundException(message);

		assertEquals(message, exception.getMessage());
	}

	@Test
	void isRuntimeException() {
		UrlNotFoundException exception = new UrlNotFoundException("message");

		assertInstanceOf(RuntimeException.class, exception);
	}

	@Test
	void constructor_withEmptyMessage() {
		UrlNotFoundException exception = new UrlNotFoundException("");

		assertEquals("", exception.getMessage());
	}

}

package com.restingcursor.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class InvalidUrlExceptionTest {

	@Test
	void constructor_setsMessage() {
		String message = "Invalid URL provided";

		InvalidUrlException exception = new InvalidUrlException(message);

		assertEquals(message, exception.getMessage());
	}

	@Test
	void isRuntimeException() {
		InvalidUrlException exception = new InvalidUrlException("message");

		assertInstanceOf(RuntimeException.class, exception);
	}

	@Test
	void constructor_withEmptyMessage() {
		InvalidUrlException exception = new InvalidUrlException("");

		assertEquals("", exception.getMessage());
	}

}

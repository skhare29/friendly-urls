package com.restingcursor.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Base62Test {

	@Test
	void encode_zero_returnsZero() {
		String result = Base62.encode(0);
		assertEquals("0", result);
	}

	@Test
	void encode_one_returnsOne() {
		String result = Base62.encode(1);
		assertEquals("1", result);
	}

	@Test
	void encode_sixtytwo_returnsTen() {
		String result = Base62.encode(62);
		assertEquals("10", result);
	}

	@Test
	void encode_sixtythree_returns11() {
		String result = Base62.encode(63);
		assertEquals("11", result);
	}

	@Test
	void encode_largeNumber_returnsValidBase62() {
		String result = Base62.encode(1000000);
		assertNotNull(result);
		assertTrue(result.matches("[0-9A-Za-z]+"), "Result should only contain base62 characters");
	}

	@Test
	void encode_maxLong_returnsValidBase62() {
		String result = Base62.encode(Long.MAX_VALUE);
		assertNotNull(result);
		assertTrue(result.matches("[0-9A-Za-z]+"), "Result should only contain base62 characters");
	}

	@Test
	void encode_differentInputs_returnsDifferentOutputs() {
		String result1 = Base62.encode(100);
		String result2 = Base62.encode(101);
		assertNotNull(result1);
		assertNotNull(result2);
		assertEquals(false, result1.equals(result2), "Different inputs should produce different outputs");
	}

}

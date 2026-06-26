package com.restingcursor.util;

public final class Base62 {

	private static final String ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";

	private Base62() {
	}

	public static String encode(long value) {
		if (value == 0) {
			return "0";
		}
		StringBuilder encoded = new StringBuilder();
		while (value > 0) {
			encoded.insert(0, ALPHABET.charAt((int) (value % 62)));
			value /= 62;
		}
		return encoded.toString();
	}

}

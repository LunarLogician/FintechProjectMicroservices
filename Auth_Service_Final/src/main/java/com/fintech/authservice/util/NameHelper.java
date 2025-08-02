package com.fintech.authservice.util;

public class NameHelper {
	public static String buildFullName(String firstName, String lastName) {
		return (firstName + " " + lastName).trim();
	}
}
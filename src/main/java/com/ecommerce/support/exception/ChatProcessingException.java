package com.ecommerce.support.exception;

public class ChatProcessingException extends RuntimeException {

	public ChatProcessingException(String message, Throwable cause) {
		super(message, cause);
	}

	public ChatProcessingException(String message) {
		super(message);
	}
}

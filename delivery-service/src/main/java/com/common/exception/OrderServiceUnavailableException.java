package com.common.exception;

public class OrderServiceUnavailableException extends RuntimeException {

	public OrderServiceUnavailableException(String message) {
		super(message);
	}
}

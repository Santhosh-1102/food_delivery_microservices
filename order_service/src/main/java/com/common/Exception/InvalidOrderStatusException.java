package com.common.Exception;

public class InvalidOrderStatusException extends RuntimeException{

	public InvalidOrderStatusException(String s) {
		super(s);
	}

}

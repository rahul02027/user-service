package com.example.demo.exception;

public class UsernameAlreadyExistsException extends RuntimeException {

	private static final long serialVersionUID = -3265865632927739366L;

	public UsernameAlreadyExistsException(String message) {
        super(message);
    }
}

package org.example.exceptions;

public class InvalidCredentialsException extends RuntimeException {
    public static final String INVALID_CREDENTIALS_MSG = "Invalid credentials. Please try again.";

    public InvalidCredentialsException() {
        super(INVALID_CREDENTIALS_MSG);
    }
}

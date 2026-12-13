package org.example.exceptions;

public class InternalConflictException extends RuntimeException {

    public InternalConflictException() {
        super("Error: internal conflict.");
    }
}

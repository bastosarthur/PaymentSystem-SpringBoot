package org.example.Exceptions;

public class ResourceAlreadyRegisteredException extends RuntimeException {

    public ResourceAlreadyRegisteredException(String message) {
        super(message);
    }
}

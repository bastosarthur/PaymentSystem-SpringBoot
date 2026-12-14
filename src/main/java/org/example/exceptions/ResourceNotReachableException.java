package org.example.exceptions;

public class ResourceNotReachableException extends RuntimeException {

    public ResourceNotReachableException() {
        super(ErrorMessages.ACCESS_DENIED);
    }
}

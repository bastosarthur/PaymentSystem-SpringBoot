package org.example.exceptions;

public class InsufficientBalanceException extends RuntimeException {

    public InsufficientBalanceException() {
        super("Error: insufficient balance.");
    }
}

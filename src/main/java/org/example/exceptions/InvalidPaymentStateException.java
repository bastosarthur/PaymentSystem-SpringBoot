package org.example.exceptions;

public class InvalidPaymentStateException extends RuntimeException {

    public static final String INVALID_PAYMENT_STATE_MSG = "Payment is already APPROVED or FAILED.";

    public InvalidPaymentStateException() {
        super(INVALID_PAYMENT_STATE_MSG);
    }
}

package org.example.dto.responses;

import org.example.dto.projections.PaymentRequestSummary;
import org.example.dto.projections.PaymentSummary;

import java.util.List;

public class PaymentDetailsResponse {
    private final PaymentSummary payment;
    private final List<PaymentRequestSummary> requests;

    public PaymentDetailsResponse(PaymentSummary payment, List<PaymentRequestSummary> requests) {
        this.payment = payment;
        this.requests = requests;
    }

    public PaymentSummary getPayment() {
        return payment;
    }

    public List<PaymentRequestSummary> getRequestsList() {
        return requests;
    }

}

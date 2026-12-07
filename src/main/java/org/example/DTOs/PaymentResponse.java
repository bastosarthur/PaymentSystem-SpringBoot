package org.example.DTOs;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PaymentResponse {

    private Long paymentId;
    //private Long payRequestId;
    //LocalDateTime payRequestExpiration;
    BigDecimal amount;
    //private String paymentMethod;
    //private String pixCopiaECola;
    //private String boletoCode;
    private PayReqResponse payRequest;

    protected PaymentResponse() {}

    /*
    public PaymentResponse(Long paymentId, Long payRequestId, LocalDateTime payRequestExpiration,
                           BigDecimal amount, String paymentMethod) {
        this.paymentId = paymentId;
        //this.payRequestId = payRequestId;
        ///this.payRequestExpiration = payRequestExpiration;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
    }

     */
    public PaymentResponse(Long paymentId, BigDecimal amount, PayReqResponse payRequest) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.payRequest = payRequest;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long newPaymentId) {
        this.paymentId = newPaymentId;
    }

    public PayReqResponse getPayRequest() {
        return payRequest;
    }

    public void setPayRequest(PayReqResponse newPayRequest) {
        this.payRequest = newPayRequest;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal newAmount) {
        this.amount = newAmount;
    }

    /*
    public Long getPayRequestId() {
        return payRequestId;
    }

    public void setPayRequestId(Long newPayRequestId) {
        this.payRequestId = newPayRequestId;
    }

    public LocalDateTime getExpirationDate() {
        return payRequestExpiration;
    }

    public void setExpirationDate(LocalDateTime newExpirationDate) {
        this.payRequestExpiration = newExpirationDate;
    }



    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String newPaymentMethod) {
        this.paymentMethod = newPaymentMethod;
    }

     */
}

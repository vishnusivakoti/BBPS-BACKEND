package com.OneIndiaPay.dto;

import lombok.Data;

@Data
public class GeneratePaymentRequest {
    private BillFetchRequest fetchRequest;
    private BillFetchResponse fetchResponse;
    private String paymentMode;
    private String billerAdhoc;
}

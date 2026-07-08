package com.OneIndiaPay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrepaidPaymentRequest {
    private String billerId;
    private String mobileNumber;
    private String location;
    private String circle;
    private String amount;
    private String customerMobile;
    private String planId;
}

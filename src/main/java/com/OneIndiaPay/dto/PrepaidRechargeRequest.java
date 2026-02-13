package com.OneIndiaPay.dto;

import lombok.Data;

@Data
public class PrepaidRechargeRequest {
    private String mobileNumber;
    private String circle;  // Circle/Location
    private String customerMobile;
    private String paymentMode; // Default: Cash
    private String customerEmail;
    private String customerAdhaar;
    private String customerPan;
    
    // Plan and Amount Info
    private String planId; // Optional: Plan ID (Id parameter)
    private Long amount; // Amount in paise
}

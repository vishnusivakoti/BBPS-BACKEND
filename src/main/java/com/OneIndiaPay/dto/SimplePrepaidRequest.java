package com.OneIndiaPay.dto;

import lombok.Data;

@Data
public class SimplePrepaidRequest {
    private String mobileNumber;
    private String location;
    private String amount; // in paise
    private String customerMobile;
    private String planId; // Optional: Plan ID
}

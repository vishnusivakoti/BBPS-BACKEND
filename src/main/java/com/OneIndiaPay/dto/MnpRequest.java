package com.OneIndiaPay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MnpRequest {
    @JsonProperty("CorporateNo")
    private String CorporateNo;
    
    @JsonProperty("MobileNo")
    private String MobileNo;
    
    @JsonProperty("SystemReferenceNo")
    private String SystemReferenceNo;
    
    @JsonProperty("APIChecksum")
    private String APIChecksum;
}

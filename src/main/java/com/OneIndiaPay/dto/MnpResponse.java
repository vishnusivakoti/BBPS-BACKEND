package com.OneIndiaPay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MnpResponse {
    private String responseCode;
    private String responseReason;
    private ErrorInfo errorInfo;
    
    @JsonProperty("MobileNo")
    private String MobileNo;
    
    @JsonProperty("SystemReferenceNo")
    private String SystemReferenceNo;
    
    @JsonProperty("CorpRefNo")
    private String CorpRefNo;
    
    @JsonProperty("CurrentOperator")
    private String CurrentOperator;
    
    @JsonProperty("CurrentLocation")
    private String CurrentLocation;
    
    @JsonProperty("PreviousOperator")
    private String PreviousOperator;
    
    @JsonProperty("PreviousLocation")
    private String PreviousLocation;
    
    @JsonProperty("Ported")
    private Boolean Ported;
    
    @JsonProperty("Charged")
    private String Charged;
    
    @JsonProperty("Error")
    private String Error;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorInfo {
        private List<ErrorDetail> error;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorDetail {
        private String errorCode;
        private String errorMessage;
    }
}

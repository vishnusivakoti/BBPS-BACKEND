package com.OneIndiaPay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RechargePlanResponse {
    private String responseCode;
    private String responseReason;
    private RechargePlan rechargePlan;
    private ErrorInfo errorInfo;
    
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
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RechargePlan {
        private List<PlanDetail> rechargePlansDetails;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlanDetail {
        @JsonProperty("amount")
        private String amount;
        
        @JsonProperty("description")
        private String description;
        
        @JsonProperty("locationName")
        private String locationName;
        
        @JsonProperty("planName")
        private String planName;
        
        @JsonProperty("serviceProviderName")
        private String serviceProviderName;
        
        @JsonProperty("talktime")
        private String talktime;
        
        @JsonProperty("validity")
        private String validity;
    }
}

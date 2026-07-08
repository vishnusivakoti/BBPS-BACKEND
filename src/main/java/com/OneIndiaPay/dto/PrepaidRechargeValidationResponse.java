package com.OneIndiaPay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrepaidRechargeValidationResponse {
    private String responseCode;
    private String responseReason;
    private String refId;
    private String txnRefId;
    private String inputParam;
    private String agentId;
    private String rechargeAmount;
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
}

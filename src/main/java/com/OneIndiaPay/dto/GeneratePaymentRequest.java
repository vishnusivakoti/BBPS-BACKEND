package com.OneIndiaPay.dto;

import lombok.Data;
import java.util.List;

@Data
public class GeneratePaymentRequest {
    private BillFetchRequest billFetchRequest;
    private BillFetchResponse billFetchResponse;
    private String paymentMode;
    private String selectedAmountOption;
    
    @Data
    public static class BillFetchRequest {
        private String agentId;
        private AgentDeviceInfo agentDeviceInfo;
        private CustomerInfo customerInfo;
        private String billerId;
        private InputParams inputParams;
    }
    
    @Data
    public static class AgentDeviceInfo {
        private String ip;
        private String initChannel;
        private String mac;
    }
    
    @Data
    public static class CustomerInfo {
        private String customerMobile;
        private String REMITTER_NAME;
        private String customerEmail;
        private String customerAdhaar;
        private String customerPan;
    }
    
    @Data
    public static class BillFetchResponse {
        private String responseCode;
        private String billerId;
        private String requestId;
        private InputParams inputParams;
        private BillerResponse billerResponse;
        private AdditionalInfo additionalInfo;
        private ErrorInfo errorInfo;
    }
    
    @Data
    public static class ErrorInfo {
        private List<Error> error;
    }
    
    @Data
    public static class Error {
        private String errorCode;
        private String errorMessage;
    }
    
    @Data
    public static class InputParams {
        private List<InputParam> input;
    }
    
    @Data
    public static class InputParam {
        private String paramName;
        private String paramValue;
    }
    
    @Data
    public static class BillerResponse {
        private String billAmount;
        private String billNumber;
        private String customerName;
        private String billDate;
        private String dueDate;
        private String billPeriod;
        private AmountOptions amountOptions;
    }
    
    @Data
    public static class AmountOptions {
        private List<Option> option;
    }
    
    @Data
    public static class Option {
        private String amountName;
        private String amountValue;
    }
    
    @Data
    public static class AdditionalInfo {
        private List<Info> info;
    }
    
    @Data
    public static class Info {
        private String infoName;
        private String infoValue;
    }
}

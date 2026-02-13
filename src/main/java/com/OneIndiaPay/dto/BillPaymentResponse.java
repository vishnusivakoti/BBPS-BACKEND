package com.OneIndiaPay.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import javax.xml.bind.annotation.*;
import java.util.List;

@Data
@XmlRootElement(name = "ExtBillPayResponse")
@XmlAccessorType(XmlAccessType.FIELD)
@JsonIgnoreProperties(ignoreUnknown = true)
public class BillPaymentResponse {
    
    @XmlElement(name = "responseCode")
    private String responseCode;
    
    @XmlElement(name = "responseReason")
    private String responseReason;
    
    @XmlElement(name = "txnRefId")
    private String txnRefId;
    
    @XmlElement(name = "requestId")
    private String requestId;
    
    @XmlElement(name = "approvalRefNumber")
    private String approvalRefNumber;
    
    @XmlElement(name = "txnRespType")
    private String txnRespType;
    
    @XmlElement(name = "RespAmount")
    private String respAmount;
    
    @XmlElement(name = "RespBillDate")
    private String respBillDate;
    
    @XmlElement(name = "RespBillNumber")
    private String respBillNumber;
    
    @XmlElement(name = "RespCustomerName")
    private String respCustomerName;
    
    @XmlElement(name = "CustConvFee")
    private String custConvFee;
    
    @XmlElement(name = "errorInfo")
    @JsonProperty("errorInfo")
    private ErrorInfo errorInfo;
    
    @JsonProperty("vErrorRootVO")
    private ErrorInfo vErrorRootVO;
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class ErrorInfo {
        @XmlElement(name = "error")
        private List<Error> error;
    }
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Error {
        @XmlElement(name = "errorCode")
        private String errorCode;
        
        @XmlElement(name = "errorMessage")
        private String errorMessage;
    }
}
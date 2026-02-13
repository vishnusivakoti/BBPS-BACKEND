package com.OneIndiaPay.dto;

import lombok.Data;
import javax.xml.bind.annotation.*;
import java.util.List;

@Data
@XmlRootElement(name = "transactionStatusResp")
@XmlAccessorType(XmlAccessType.FIELD)
public class TransactionStatusResponse {
    
    @XmlElement(name = "responseCode")
    private String responseCode;
    
    @XmlElement(name = "responseReason")
    private String responseReason;
    
    @XmlElement(name = "txnList")
    private List<TxnInfo> txnList;
    
    @XmlElement(name = "errorInfo")
    private ErrorInfo errorInfo;
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class TxnInfo {
        @XmlElement(name = "agentId")
        private String agentId;
        
        @XmlElement(name = "amount")
        private String amount;
        
        @XmlElement(name = "billerId")
        private String billerId;
        
        @XmlElement(name = "txnDate")
        private String txnDate;
        
        @XmlElement(name = "txnReferenceId")
        private String txnReferenceId;
        
        @XmlElement(name = "txnStatus")
        private String txnStatus;
        
        @XmlElement(name = "mobile")
        private String mobile;
        
        @XmlElement(name = "approvalRefNumber")
        private String approvalRefNumber;
        
        @XmlElement(name = "inputParams")
        private List<InputParam> inputParams;
        
        @XmlElement(name = "txnRespType")
        private String txnRespType;
        
        @XmlElement(name = "custConvFee")
        private String custConvFee;
        
        @XmlElement(name = "respBillNumber")
        private String respBillNumber;
        
        @XmlElement(name = "respBillPeriod")
        private String respBillPeriod;
        
        @XmlElement(name = "respCustomerName")
        private String respCustomerName;
        
        @XmlElement(name = "respDueDate")
        private String respDueDate;
    }
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class InputParam {
        @XmlElement(name = "paramName")
        private String paramName;
        
        @XmlElement(name = "paramValue")
        private String paramValue;
    }
    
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

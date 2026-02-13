package com.OneIndiaPay.dto;

import lombok.Data;
import javax.xml.bind.annotation.*;
import java.util.List;

@Data
@XmlRootElement(name = "billFetchResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class BillFetchResponse {
    
    @XmlElement(name = "responseCode")
    private String responseCode;
    
    @XmlElement(name = "requestId")
    private String requestId;
    
    @XmlElement(name = "inputParams")
    private InputParams inputParams;
    
    @XmlElement(name = "billerResponse")
    private BillerResponse billerResponse;
    
    @XmlElement(name = "additionalInfo")
    private AdditionalInfo additionalInfo;
    
    @XmlElement(name = "errorInfo")
    private ErrorInfo errorInfo;
    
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
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class InputParams {
        @XmlElement(name = "input")
        private List<Input> input;
    }
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Input {
        @XmlElement(name = "paramName")
        private String paramName;
        
        @XmlElement(name = "paramValue")
        private String paramValue;
    }
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class BillerResponse {
        @XmlElement(name = "amountOptions")
        private AmountOptions amountOptions;
        
        @XmlElement(name = "billAmount")
        private String billAmount;
        
        @XmlElement(name = "billDate")
        private String billDate;
        
        @XmlElement(name = "billNumber")
        private String billNumber;
        
        @XmlElement(name = "billPeriod")
        private String billPeriod;
        
        @XmlElement(name = "customerName")
        private String customerName;
        
        @XmlElement(name = "dueDate")
        private String dueDate;
    }
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class AmountOptions {
        @XmlElement(name = "option")
        private List<Option> option;
    }
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Option {
        @XmlElement(name = "amountName")
        private String amountName;
        
        @XmlElement(name = "amountValue")
        private String amountValue;
    }
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class AdditionalInfo {
        @XmlElement(name = "info")
        private List<Info> info;
    }
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Info {
        @XmlElement(name = "infoName")
        private String infoName;
        
        @XmlElement(name = "infoValue")
        private String infoValue;
    }
}

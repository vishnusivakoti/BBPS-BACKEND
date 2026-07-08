package com.OneIndiaPay.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlRootElement(name = "billPaymentRequest")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"agentId", "billerAdhoc", "agentDeviceInfo", "customerInfo", "billerId", 
                      "inputParams", "billerResponse", "additionalInfo", "planDetails", "paymentRefId", 
                      "amountInfo", "paymentMethod", "paymentInfo"})
public class BillPaymentRequest {
    
    @XmlElement(name = "agentId")
    private String agentId;
    
    @XmlElement(name = "billerId")
    private String billerId;
    
    @XmlElement(name = "billerAdhoc")
    private Boolean billerAdhoc;
    
    @XmlElement(name = "agentDeviceInfo")
    private AgentDeviceInfo agentDeviceInfo;
    
    @XmlElement(name = "customerInfo")
    private CustomerInfo customerInfo;
    
    @XmlElement(name = "inputParams")
    private InputParams inputParams;
    
    @XmlElement(name = "billerResponse")
    private BillerResponse billerResponse;
    
    @XmlElement(name = "additionalInfo")
    private AdditionalInfo additionalInfo;
    
    @XmlElement(name = "planDetails")
    private PlanDetails planDetails;
    
    @XmlElement(name = "paymentRefId")
    private String paymentRefId;
    
    @XmlElement(name = "amountInfo")
    private AmountInfo amountInfo;
    
    @XmlElement(name = "paymentMethod")
    private PaymentMethod paymentMethod;
    
    @XmlElement(name = "paymentInfo")
    private PaymentInfo paymentInfo;
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = {"ip", "initChannel", "mac", "app", "imei", "os"})
    public static class AgentDeviceInfo {
        @XmlElement(name = "ip")
        private String ip;
        
        @XmlElement(name = "initChannel")
        private String initChannel;
        
        @XmlElement(name = "mac")
        private String mac;
        
        @XmlElement(name = "app")
        private String app;
        
        @XmlElement(name = "imei")
        private String imei;
        
        @XmlElement(name = "os")
        private String os;
    }
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = {"REMITTER_NAME", "customerMobile", "customerEmail", "customerAdhaar", "customerPan"})
    public static class CustomerInfo {
        @XmlElement(name = "REMITTER_NAME")
        @com.fasterxml.jackson.annotation.JsonProperty("REMITTER_NAME")
        private String REMITTER_NAME;
        
        @XmlElement(name = "customerMobile")
        private String customerMobile;
        
        @XmlElement(name = "customerEmail")
        private String customerEmail;
        
        @XmlElement(name = "customerAdhaar")
        private String customerAdhaar;
        
        @XmlElement(name = "customerPan")
        private String customerPan;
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
    public static class AmountInfo {
        @XmlElement(name = "amount")
        private Long amount;
        
        @XmlElement(name = "currency")
        private Integer currency;
        
        @XmlElement(name = "custConvFee")
        private Integer custConvFee;
        
        @XmlElement(name = "CCF1")
        @com.fasterxml.jackson.annotation.JsonProperty("CCF1")
        private String CCF1;
        
        @XmlElement(name = "amountTags")
        private List<AmountTag> amountTags;
    }
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class AmountTag {
        @XmlElement(name = "tagName")
        private String tagName;
        
        @XmlElement(name = "tagValue")
        private String tagValue;
    }
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class PaymentMethod {
        @XmlElement(name = "paymentMode")
        private String paymentMode;
        
        @XmlElement(name = "quickPay")
        private String quickPay = "N";
        
        @XmlElement(name = "splitPay")
        private String splitPay = "N";
    }
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = {"PAYMENT_ACCOUNT_INFO", "info"})
    public static class PaymentInfo {
        @XmlElement(name = "PAYMENT_ACCOUNT_INFO")
        @com.fasterxml.jackson.annotation.JsonProperty("PAYMENT_ACCOUNT_INFO")
        private String PAYMENT_ACCOUNT_INFO;
        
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
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class BillerResponse {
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
        
        @XmlElement(name = "amountOptions")
        private AmountOptions amountOptions;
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
    public static class PlanDetails {
        @XmlElement(name = "Id")
        private String Id;
        
        @XmlElement(name = "type")
        private String type;
    }
}
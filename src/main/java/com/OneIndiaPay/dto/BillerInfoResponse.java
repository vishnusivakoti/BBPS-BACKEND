package com.OneIndiaPay.dto;


import lombok.Data;

import javax.xml.bind.annotation.*;
import java.util.List;

@Data
@XmlRootElement(name = "billerInfoResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class BillerInfoResponse {
    
    @XmlElement(name = "responseCode")
    private String responseCode;
    
    @XmlElement(name = "biller")
    private List<Biller> biller;
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Biller {
        
        @XmlElement(name = "billerId")
        private String billerId;
        
        @XmlElement(name = "billerName")
        private String billerName;
        
        @XmlElement(name = "billerCategory")
        private String billerCategory;
        
        @XmlElement(name = "billerAdhoc")
        private String billerAdhoc;
        
        @XmlElement(name = "billerCoverage")
        private String billerCoverage;
        
        @XmlElement(name = "billerFetchRequiremet")
        private String billerFetchRequiremet;
        
        @XmlElement(name = "billerPaymentExactness")
        private String billerPaymentExactness;
        
        @XmlElement(name = "billerSupportBillValidation")
        private String billerSupportBillValidation;
        
        @XmlElement(name = "supportPendingStatus")
        private String supportPendingStatus;
        
        @XmlElement(name = "supportDeemed")
        private String supportDeemed;
        
        @XmlElement(name = "billerTimeout")
        private String billerTimeout;
        
        @XmlElement(name = "billerInputParams")
        private BillerInputParams billerInputParams;
        
        @XmlElement(name = "billerAmountOptions")
        private String billerAmountOptions;
        
        @XmlElement(name = "billerPaymentModes")
        private String billerPaymentModes;
        
        @XmlElement(name = "billerDescription")
        private String billerDescription;
        
        @XmlElement(name = "billerPaymentChannels")
        private BillerPaymentChannels billerPaymentChannels;
    }
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class BillerInputParams {
        
        @XmlElement(name = "paramInfo")
        private List<ParamInfo> paramInfo;
    }
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class ParamInfo {
        
        @XmlElement(name = "paramName")
        private String paramName;
        
        @XmlElement(name = "dataType")
        private String dataType;
        
        @XmlElement(name = "isOptional")
        private String isOptional;
        
        @XmlElement(name = "minLength")
        private String minLength;
        
        @XmlElement(name = "maxLength")
        private String maxLength;
    }
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class BillerPaymentChannels {
        
        @XmlElement(name = "paymentChannelInfo")
        private List<PaymentChannelInfo> paymentChannelInfo;
    }
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class PaymentChannelInfo {
        
        @XmlElement(name = "paymentChannelName")
        private String paymentChannelName;
        
        @XmlElement(name = "minAmount")
        private String minAmount;
        
        @XmlElement(name = "maxAmount")
        private String maxAmount;
    }
}
package com.OneIndiaPay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlRootElement(name = "billValidationResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class BillValidationResponse {
    
    @XmlElement(name = "approvalRefNo")
    private String approvalRefNo;
    
    @XmlElement(name = "responseCode")
    private String responseCode;
    
    @XmlElement(name = "responseReason")
    private String responseReason;
    
    @XmlElement(name = "complianceCode")
    private String complianceCode;
    
    @XmlElement(name = "complianceReason")
    private String complianceReason;
    
    @XmlElement(name = "additionalInfo")
    private AdditionalInfo additionalInfo;
    
    @XmlElement(name = "billerPlanResponseParam")
    private BillerPlanResponseParam billerPlanResponseParam;
    
    @XmlElement(name = "errorInfo")
    private ErrorInfo errorInfo;
    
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
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class BillerPlanResponseParam {
        @XmlElement(name = "billerPlanInfo")
        private List<BillerPlanInfo> billerPlanInfo;
    }
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class BillerPlanInfo {
        @XmlElement(name = "planType")
        private String planType;
        
        @XmlElement(name = "planInfo")
        private List<Info> planInfo;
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

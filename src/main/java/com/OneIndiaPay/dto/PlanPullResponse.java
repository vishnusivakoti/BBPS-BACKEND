package com.OneIndiaPay.dto;

import lombok.Data;
import javax.xml.bind.annotation.*;
import java.util.List;

@Data
@XmlRootElement(name = "planDetailsResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class PlanPullResponse {
    
    @XmlElement(name = "responseCode")
    private String responseCode;
    
    @XmlElement(name = "planDetails")
    private List<PlanDetail> planDetails;
    
    @XmlElement(name = "errorInfo")
    private ErrorInfo errorInfo;
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class PlanDetail {
        @XmlElement(name = "planId")
        private String planId;
        
        @XmlElement(name = "billerId")
        private String billerId;
        
        @XmlElement(name = "categoryType")
        private String categoryType;
        
        @XmlElement(name = "categorySubType")
        private String categorySubType;
        
        @XmlElement(name = "amountInRupees")
        private String amountInRupees;
        
        @XmlElement(name = "planDesc")
        private String planDesc;
        
        @XmlElement(name = "planAddnlInfo")
        private PlanAddnlInfo planAddnlInfo;
        
        @XmlElement(name = "effectiveFrom")
        private String effectiveFrom;
        
        @XmlElement(name = "effectiveTo")
        private String effectiveTo;
        
        @XmlElement(name = "status")
        private String status;
    }
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class PlanAddnlInfo {
        @XmlElement(name = "paramTag")
        private List<ParamTag> paramTag;
    }
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class ParamTag {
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

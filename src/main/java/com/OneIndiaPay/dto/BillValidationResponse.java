package com.OneIndiaPay.dto;

import lombok.Data;
import javax.xml.bind.annotation.*;
import java.util.List;

@Data
@XmlRootElement(name = "billValidationResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class BillValidationResponse {
    
    @XmlElement(name = "responseCode")
    private String responseCode;
    
    @XmlElement(name = "responseReason")
    private String responseReason;
    
    @XmlElement(name = "complianceCode")
    private String complianceCode;
    
    @XmlElement(name = "complianceReason")
    private String complianceReason;
    
    @XmlElement(name = "approvalRefNo")
    private String approvalRefNo;
    
    @XmlElement(name = "additionalInfo")
    private AdditionalInfo additionalInfo;
    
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

package com.OneIndiaPay.dto;

import lombok.Data;
import javax.xml.bind.annotation.*;
import java.util.List;

@Data
@XmlRootElement(name = "complaintRegistrationResp")
@XmlAccessorType(XmlAccessType.FIELD)
public class ComplaintRegistrationResponse {
    
    @XmlElement(name = "complaintAssigned")
    private String complaintAssigned;
    
    @XmlElement(name = "complaintId")
    private String complaintId;
    
    @XmlElement(name = "responseCode")
    private String responseCode;
    
    @XmlElement(name = "responseReason")
    private String responseReason;
    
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
}

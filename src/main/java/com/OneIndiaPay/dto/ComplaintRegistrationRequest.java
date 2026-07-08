package com.OneIndiaPay.dto;

import lombok.Data;
import javax.xml.bind.annotation.*;

@Data
@XmlRootElement(name = "complaintRegistrationReq")
@XmlAccessorType(XmlAccessType.FIELD)
public class ComplaintRegistrationRequest {
    
    @XmlElement(name = "complaintType")
    private String complaintType;
    
    @XmlElement(name = "participationType")
    private String participationType;
    
    @XmlElement(name = "agentId")
    private String agentId;
    
    @XmlElement(name = "txnRefId")
    private String txnRefId;
    
    @XmlElement(name = "billerId")
    private String billerId;
    
    @XmlElement(name = "complaintDesc")
    private String complaintDesc;
    
    @XmlElement(name = "servReason")
    private String servReason;
    
    @XmlElement(name = "complaintDisposition")
    private String complaintDisposition;
    
    // Additional fields for frontend (not sent to BillAvenue API)
    private String customerMobile;
    private String fromDate;
    private String toDate;
}

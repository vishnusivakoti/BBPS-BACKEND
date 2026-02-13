package com.OneIndiaPay.dto;

import lombok.Data;
import javax.xml.bind.annotation.*;

@Data
@XmlRootElement(name = "complaintTrackingReq")
@XmlAccessorType(XmlAccessType.FIELD)
public class ComplaintTrackingRequest {
    
    @XmlElement(name = "complaintId")
    private String complaintId;
}

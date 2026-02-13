package com.OneIndiaPay.dto;

import lombok.Data;
import javax.xml.bind.annotation.*;

@Data
@XmlRootElement(name = "transactionStatusReq")
@XmlAccessorType(XmlAccessType.FIELD)
public class TransactionStatusRequest {
    
    @XmlElement(name = "trackType")
    private String trackType;
    
    @XmlElement(name = "trackValue")
    private String trackValue;
    
    @XmlElement(name = "fromDate")
    private String fromDate;
    
    @XmlElement(name = "toDate")
    private String toDate;
}

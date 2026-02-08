package com.OneIndiaPay.dto;

import lombok.Data;

import javax.xml.bind.annotation.*;

@Data
@XmlRootElement(name = "ApiResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class BillAvenueApiResponse {
    
    @XmlElement(name = "success")
    private Boolean success;
    
    @XmlElement(name = "message")
    private String message;
    
    @XmlElement(name = "errorCode")
    private String errorCode;
    
    @XmlElement(name = "data")
    private String data;
    
    @XmlElement(name = "transactionId")
    private String transactionId;
    
    @XmlElement(name = "status")
    private String status;
}

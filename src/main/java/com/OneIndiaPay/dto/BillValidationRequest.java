package com.OneIndiaPay.dto;

import lombok.Data;
import javax.xml.bind.annotation.*;
import java.util.List;

@Data
@XmlRootElement(name = "billValidationRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class BillValidationRequest {
    
    @XmlElement(name = "agentId")
    private String agentId;
    
    @XmlElement(name = "billerId")
    private String billerId;
    
    @XmlElement(name = "inputParams")
    private InputParams inputParams;
    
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
}

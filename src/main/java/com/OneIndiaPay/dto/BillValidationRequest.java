package com.OneIndiaPay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlRootElement(name = "billValidationRequest")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"agentId", "billerId", "inputParams"})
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

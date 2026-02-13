package com.OneIndiaPay.dto;

import lombok.Data;
import javax.xml.bind.annotation.*;
import java.util.List;

@Data
@XmlRootElement(name = "billFetchRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class BillFetchRequest {
    
    @XmlElement(name = "agentId")
    private String agentId;
    
    @XmlElement(name = "agentDeviceInfo")
    private AgentDeviceInfo agentDeviceInfo;
    
    @XmlElement(name = "customerInfo")
    private CustomerInfo customerInfo;
    
    @XmlElement(name = "billerId")
    private String billerId;
    
    @XmlElement(name = "inputParams")
    private InputParams inputParams;
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class AgentDeviceInfo {
        @XmlElement(name = "ip")
        private String ip;
        
        @XmlElement(name = "initChannel")
        private String initChannel;
        
        @XmlElement(name = "mac")
        private String mac;
        
        @XmlElement(name = "imei")
        private String imei;
        
        @XmlElement(name = "os")
        private String os;
        
        @XmlElement(name = "app")
        private String app;
    }
    
    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class CustomerInfo {
        @XmlElement(name = "customerMobile")
        private String customerMobile;
        
        @XmlElement(name = "customerEmail")
        private String customerEmail;
        
        @XmlElement(name = "customerAdhaar")
        private String customerAdhaar;
        
        @XmlElement(name = "customerPan")
        private String customerPan;
    }
    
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

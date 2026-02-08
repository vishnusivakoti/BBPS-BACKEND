package com.OneIndiaPay.config;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "billavenue")
public class BillAvenueConfig {
    
    private String agentId;
    private String accessCode;
    private String workingKey;
    private String instituteId;
    private String iv;
    private String baseUrl;
    
    // API Endpoints
    private Endpoints endpoints = new Endpoints();
    
    @Data
    public static class Endpoints {
        private String billerInfo = "/extMdmCntrl/mdmRequestNew/xml";
        private String billFetch = "/extBillCntrl/billFetchRequest/xml";
        private String billPayment = "/extBillPayCntrl/billPayRequest/xml";
        private String transactionStatus = "/transactionStatus/fetchInfo/xml";
    }
}
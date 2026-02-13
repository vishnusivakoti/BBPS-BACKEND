package com.OneIndiaPay.Service;

import com.OneIndiaPay.config.BillAvenueConfig;
import com.OneIndiaPay.dto.BillPaymentResponse;
import com.OneIndiaPay.dto.SimplePrepaidRequest;
import com.OneIndiaPay.exception.BillAvenueException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Unmarshaller;
import java.io.StringReader;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SimplePrepaidRechargeService {
    
    private final BillAvenueConfig config;
    private final EncryptionService encryptionService;
    private final RestTemplate restTemplate;
    
    public BillPaymentResponse recharge(SimplePrepaidRequest request) {
        log.info("=== Simple Prepaid Recharge for mobile: {} ===", request.getMobileNumber());
        
        try {
            String xmlRequest = buildXmlRequest(request);
            log.info("XML Request:\n{}", xmlRequest);
            
            String encryptedRequest = encryptionService.encrypt(xmlRequest, config.getWorkingKey(), config.getIv());
            log.info("Encrypted. Length: {}", encryptedRequest.length());
            
            String requestId = UUID.randomUUID().toString().replace("-", "");
            log.info("Request ID: {}", requestId);
            
            String url = config.getBaseUrl() + config.getEndpoints().getBillPayment();
            log.info("URL: {}", url);
            
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("accessCode", config.getAccessCode());
            formData.add("encRequest", encryptedRequest);
            formData.add("requestId", requestId);
            formData.add("ver", "1.0");
            formData.add("instituteId", config.getInstituteId());
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(formData, headers);
            
            log.info("Sending POST...");
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            log.info("Status: {}", response.getStatusCode());
            
            String decryptedResponse = encryptionService.decrypt(response.getBody(), config.getWorkingKey(), config.getIv());
            log.info("Decrypted:\n{}", decryptedResponse);
            
            BillPaymentResponse billPaymentResponse = parseXmlResponse(decryptedResponse);
            log.info("=== Response Code: {} ===", billPaymentResponse.getResponseCode());
            
            return billPaymentResponse;
            
        } catch (Exception e) {
            log.error("Error", e);
            throw new BillAvenueException("Failed: " + e.getMessage());
        }
    }
    
    private String buildXmlRequest(SimplePrepaidRequest request) {
        String paymentRefId = UUID.randomUUID().toString().replace("-", "");
        
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        xml.append("<billPaymentRequest>");
        
        // agentId
        xml.append("<agentId>CC01CC01513515340681</agentId>");
        
        // billerAdhoc
        xml.append("<billerAdhoc>true</billerAdhoc>");
        
        // agentDeviceInfo
        xml.append("<agentDeviceInfo>");
        xml.append("<ip>122.169.114.135</ip>");
        xml.append("<initChannel>AGT</initChannel>");
        xml.append("<mac>40-8D-5C-46-7A-B2</mac>");
        xml.append("</agentDeviceInfo>");
        
        // customerInfo
        xml.append("<customerInfo>");
        xml.append("<customerMobile>").append(request.getCustomerMobile()).append("</customerMobile>");
        xml.append("<customerEmail>kishor.anand@avenues.info</customerEmail>");
        xml.append("<customerAdhaar>548550008000</customerAdhaar>");
        xml.append("<customerPan>HJAUI4588H</customerPan>");
        xml.append("</customerInfo>");
        
        // billerId
        xml.append("<billerId>OU12ADDN0NAT01</billerId>");
        
        // inputParams
        xml.append("<inputParams>");
        xml.append("<input>");
        xml.append("<paramName>Mobile Number</paramName>");
        xml.append("<paramValue>").append(request.getMobileNumber()).append("</paramValue>");
        xml.append("</input>");
        xml.append("<input>");
        xml.append("<paramName>Circle</paramName>");
        xml.append("<paramValue>").append(request.getLocation()).append("</paramValue>");
        xml.append("</input>");
        if (request.getPlanId() != null && !request.getPlanId().isEmpty()) {
            xml.append("<input>");
            xml.append("<paramName>Id</paramName>");
            xml.append("<paramValue>").append(request.getPlanId()).append("</paramValue>");
            xml.append("</input>");
        }
        xml.append("</inputParams>");
        
        // paymentRefId
        xml.append("<paymentRefId>").append(paymentRefId).append("</paymentRefId>");
        
        // amountInfo
        xml.append("<amountInfo>");
        xml.append("<amount>").append(request.getAmount()).append("</amount>");
        xml.append("<currency>356</currency>");
        xml.append("<custConvFee>0</custConvFee>");
        xml.append("</amountInfo>");
        
        // paymentMethod
        xml.append("<paymentMethod>");
        xml.append("<paymentMode>Cash</paymentMode>");
        xml.append("<quickPay>N</quickPay>");
        xml.append("<splitPay>N</splitPay>");
        xml.append("</paymentMethod>");
        
        // paymentInfo
        xml.append("<paymentInfo>");
        xml.append("<info>");
        xml.append("<infoName>Remarks</infoName>");
        xml.append("<infoValue>Received</infoValue>");
        xml.append("</info>");
        xml.append("</paymentInfo>");
        
        xml.append("</billPaymentRequest>");
        return xml.toString();
    }
    
    private BillPaymentResponse parseXmlResponse(String xml) {
        try {
            JAXBContext context = JAXBContext.newInstance(BillPaymentResponse.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            return (BillPaymentResponse) unmarshaller.unmarshal(new StringReader(xml));
        } catch (Exception e) {
            log.error("Parse failed", e);
            throw new RuntimeException("Parse failed: " + e.getMessage(), e);
        }
    }
}

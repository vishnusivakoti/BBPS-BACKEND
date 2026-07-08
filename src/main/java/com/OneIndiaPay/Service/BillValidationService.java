package com.OneIndiaPay.Service;

import java.io.StringReader;
import java.io.StringWriter;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.OneIndiaPay.config.BillAvenueConfig;
import com.OneIndiaPay.dto.BillValidationRequest;
import com.OneIndiaPay.dto.BillValidationResponse;
import com.OneIndiaPay.exception.BillAvenueException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class BillValidationService {
    
    private final BillAvenueConfig config;
    private final EncryptionService encryptionService;
    private final RequestIdGenerator requestIdGenerator;
    private final RestTemplate restTemplate;
    
    public BillValidationResponse validateBill(BillValidationRequest request) {
        
        log.info("=== Starting Bill Validation for Biller ID: {} ===", request.getBillerId());
        
        // Set default agentId if not provided
        if (request.getAgentId() == null || request.getAgentId().isEmpty()) {
            request.setAgentId("CC01CC01513515340681");
        }
        
        try {
            String xmlRequest = convertToXml(request);
            log.info("XML Request created:\n{}", xmlRequest);
            
            String encryptedRequest = encryptionService.encrypt(
                    xmlRequest,
                    config.getWorkingKey(),
                    config.getIv()
            );
            log.info("Request encrypted successfully. Length: {}", encryptedRequest.length());
            
            String requestId = requestIdGenerator.generate();
            log.info("Generated Request ID: {}", requestId);
            
            String url = config.getBaseUrl() + "/extBillValCntrl/billValidationRequest/xml";
            log.info("API URL: {}", url);
            
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("accessCode", config.getAccessCode());
            formData.add("encRequest", encryptedRequest);
            formData.add("requestId", requestId);
            formData.add("ver", "1.0");
            formData.add("instituteId", config.getInstituteId());
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(formData, headers);
            
            log.info("Sending POST request to BillAvenue...");
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            
            log.info("Response received. Status: {}", response.getStatusCode());
            
            String responseBody = response.getBody();
            if (responseBody == null || responseBody.isEmpty()) {
                throw new BillAvenueException("Empty response received");
            }
            
            log.info("Response body length: {}", responseBody.length());
            
            String encryptedData = responseBody.trim();
            
            String decryptedResponse = encryptionService.decrypt(
                    encryptedData,
                    config.getWorkingKey(),
                    config.getIv()
            );
            
            log.info("Response decrypted successfully");
            log.info("Decrypted XML Response:\n{}", decryptedResponse);
            
            BillValidationResponse validationResponse = convertFromXml(decryptedResponse);
            log.info("=== Bill Validation completed. Response Code: {} ===", validationResponse.getResponseCode());
            
            return validationResponse;
            
        } catch (Exception e) {
            log.error("Error in validateBill", e);
            throw new BillAvenueException("Failed to validate bill: " + e.getMessage());
        }
    }
    
    private String convertToXml(BillValidationRequest request) {
        try {
            JAXBContext context = JAXBContext.newInstance(BillValidationRequest.class);
            Marshaller marshaller = context.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, false);
            marshaller.setProperty(Marshaller.JAXB_FRAGMENT, true);
            marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");
            
            StringWriter writer = new StringWriter();
            marshaller.marshal(request, writer);
            return writer.toString();
        } catch (Exception e) {
            log.error("Failed to convert request to XML", e);
            throw new RuntimeException("XML conversion failed", e);
        }
    }
    
    private BillValidationResponse convertFromXml(String xml) {
        try {
            JAXBContext context = JAXBContext.newInstance(BillValidationResponse.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            StringReader reader = new StringReader(xml);
            return (BillValidationResponse) unmarshaller.unmarshal(reader);
        } catch (Exception e) {
            log.error("Failed to parse XML response", e);
            throw new RuntimeException("XML parsing failed: " + e.getMessage(), e);
        }
    }
}

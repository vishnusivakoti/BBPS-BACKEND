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
import com.OneIndiaPay.dto.TransactionStatusRequest;
import com.OneIndiaPay.dto.TransactionStatusResponse;
import com.OneIndiaPay.exception.BillAvenueException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionStatusService {
    
    private final BillAvenueConfig config;
    private final EncryptionService encryptionService;
    private final RequestIdGenerator requestIdGenerator;
    private final RestTemplate restTemplate;
    
    public TransactionStatusResponse getTransactionStatus(TransactionStatusRequest request) {
        
        log.info("=== Starting Transaction Status Request for trackType: {}, trackValue: {} ===", 
                request.getTrackType(), request.getTrackValue());
        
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
            
            String url = config.getBaseUrl() + "/transactionStatus/fetchInfo/xml";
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
            
            String decryptedResponse = encryptionService.decrypt(
                    responseBody.trim(),
                    config.getWorkingKey(),
                    config.getIv()
            );
            
            log.info("Response decrypted successfully");
            log.info("Decrypted XML Response:\n{}", decryptedResponse);
            
            TransactionStatusResponse statusResponse = convertFromXml(decryptedResponse);
            log.info("=== Transaction Status completed. Response Code: {} ===", statusResponse.getResponseCode());
            
            return statusResponse;
            
        } catch (Exception e) {
            log.error("Error in getTransactionStatus", e);
            throw new BillAvenueException("Failed to fetch transaction status: " + e.getMessage());
        }
    }
    
    private String convertToXml(TransactionStatusRequest request) {
        try {
            JAXBContext context = JAXBContext.newInstance(TransactionStatusRequest.class);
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
    
    private TransactionStatusResponse convertFromXml(String xml) {
        try {
            JAXBContext context = JAXBContext.newInstance(TransactionStatusResponse.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            
            StringReader reader = new StringReader(xml);
            return (TransactionStatusResponse) unmarshaller.unmarshal(reader);
            
        } catch (Exception e) {
            log.error("Failed to parse XML response", e);
            log.error("XML that failed to parse:\n{}", xml);
            throw new RuntimeException("XML parsing failed: " + e.getMessage(), e);
        }
    }
}

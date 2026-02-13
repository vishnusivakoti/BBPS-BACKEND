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
import org.springframework.web.client.RestTemplate;

import com.OneIndiaPay.config.BillAvenueConfig;
import com.OneIndiaPay.dto.BillAvenueApiResponse;
import com.OneIndiaPay.dto.PlanPullRequest;
import com.OneIndiaPay.dto.PlanPullResponse;
import com.OneIndiaPay.exception.BillAvenueException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlanPullService {
    
    private final BillAvenueConfig config;
    private final EncryptionService encryptionService;
    private final RequestIdGenerator requestIdGenerator;
    private final RestTemplate restTemplate;
    
    public PlanPullResponse getPlanDetails(PlanPullRequest request) {
        
        log.info("=== Starting Plan Pull for {} biller(s) ===", request.getBillerId().size());
        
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
            
            // Build URL with query parameters (like Biller Info API)
            String url = config.getBaseUrl() + "/extPlanMDM/planMdmRequest/xml"
                    + "?accessCode=" + config.getAccessCode()
                    + "&requestId=" + requestId
                    + "&ver=1.0"
                    + "&instituteId=" + config.getInstituteId();
            log.info("API URL: {}", url);
            
            // Send encrypted request as raw body (like Biller Info API)
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            
            HttpEntity<String> entity = new HttpEntity<>(encryptedRequest, headers);
            
            log.info("Sending POST request to BillAvenue with encRequest as raw body...");
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            
            String responseBody = response.getBody().trim();
            log.info("Response body length: {}", responseBody.length());
            
            // Check if response is XML wrapped or direct encrypted data
            String encryptedData;
            if (responseBody.startsWith("<")) {
                log.info("Response is XML wrapped, parsing...");
                BillAvenueApiResponse apiResponse = convertApiResponseFromXml(responseBody);
                
                if (apiResponse.getSuccess() == null || !apiResponse.getSuccess()) {
                    throw new BillAvenueException("API error: " + apiResponse.getMessage());
                }
                
                encryptedData = apiResponse.getData();
            } else {
                log.info("Response is direct encrypted data");
                encryptedData = responseBody;
            }
            
            String decryptedResponse = encryptionService.decrypt(
                    encryptedData.trim(),
                    config.getWorkingKey(),
                    config.getIv()
            );
            
            log.info("XML Response:\n{}", decryptedResponse);
            
            // Check if it's an error response
            if (decryptedResponse.contains("<billerInfoResponse>") || decryptedResponse.contains("<errorInfo>")) {
                log.error("Received error response from BillAvenue: {}", decryptedResponse);
                
                // Extract error details if possible
                if (decryptedResponse.contains("<errorCode>")) {
                    String errorCode = decryptedResponse.substring(
                        decryptedResponse.indexOf("<errorCode>") + 11,
                        decryptedResponse.indexOf("</errorCode>")
                    );
                    String errorMessage = decryptedResponse.substring(
                        decryptedResponse.indexOf("<errorMessage>") + 14,
                        decryptedResponse.indexOf("</errorMessage>")
                    );
                    throw new BillAvenueException("BillAvenue Error [" + errorCode + "]: " + errorMessage);
                }
                throw new BillAvenueException("BillAvenue returned error response");
            }
            
            PlanPullResponse planResponse = convertFromXml(decryptedResponse);
            log.info("=== Plan Pull completed. Response Code: {} ===", planResponse.getResponseCode());
            
            return planResponse;
            
        } catch (Exception e) {
            log.error("Error in getPlanDetails", e);
            throw new BillAvenueException("Failed to fetch plan details: " + e.getMessage());
        }
    }
    
    private String convertToXml(PlanPullRequest request) {
        try {
            JAXBContext context = JAXBContext.newInstance(PlanPullRequest.class);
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
    
    private PlanPullResponse convertFromXml(String xml) {
        try {
            JAXBContext context = JAXBContext.newInstance(PlanPullResponse.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            
            StringReader reader = new StringReader(xml);
            return (PlanPullResponse) unmarshaller.unmarshal(reader);
            
        } catch (Exception e) {
            log.error("Failed to parse XML response", e);
            throw new RuntimeException("XML parsing failed: " + e.getMessage(), e);
        }
    }
    
    private BillAvenueApiResponse convertApiResponseFromXml(String xml) {
        try {
            JAXBContext context = JAXBContext.newInstance(BillAvenueApiResponse.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            
            StringReader reader = new StringReader(xml);
            return (BillAvenueApiResponse) unmarshaller.unmarshal(reader);
            
        } catch (Exception e) {
            log.error("Failed to parse API response XML", e);
            throw new RuntimeException("API response XML parsing failed: " + e.getMessage(), e);
        }
    }
}

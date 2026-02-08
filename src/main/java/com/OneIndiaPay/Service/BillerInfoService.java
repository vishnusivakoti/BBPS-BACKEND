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
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.OneIndiaPay.config.BillAvenueConfig;
import com.OneIndiaPay.dto.BillAvenueApiResponse;
import com.OneIndiaPay.dto.BillerInfoRequest;
import com.OneIndiaPay.dto.BillerInfoResponse;
import com.OneIndiaPay.exception.BillAvenueException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class BillerInfoService {
    
    private final BillAvenueConfig config;
    private final EncryptionService encryptionService;
    private final RequestIdGenerator requestIdGenerator;
    private final RestTemplate restTemplate;
    
    /**
     * Fetch biller information from BillAvenue
     */
    public BillerInfoResponse getBillerInfo(String billerId) {
        
        log.info("=== Starting Biller Info Request for Biller ID: {} ===", billerId);
        
        try {
            // Step 1: Create XML Request
            BillerInfoRequest request = new BillerInfoRequest(billerId);
            String xmlRequest = convertToXml(request);
            log.info("XML Request created:\n{}", xmlRequest);
            
            // Step 2: Encrypt the XML request
            String encryptedRequest = encryptionService.encrypt(
                    xmlRequest,
                    config.getWorkingKey(),
                    config.getIv()
            );
            log.info("Request encrypted successfully. Encrypted length: {}", encryptedRequest.length());
            log.debug("Encrypted request (first 100 chars): {}", 
                    encryptedRequest.substring(0, Math.min(100, encryptedRequest.length())));
            
            // Step 3: Generate unique Request ID
            String requestId = requestIdGenerator.generate();
            log.info("Generated Request ID: {}", requestId);
            
            // Step 4: Build API URL and make request
            String url = config.getBaseUrl() + config.getEndpoints().getBillerInfo();
            log.info("API URL: {}", url);
            
            // Step 5: Prepare POST parameters (as form data, NOT in URL)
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
            
            // Step 6: Get API response (XML wrapper)
            String apiResponseXml = response.getBody();
            if (apiResponseXml == null || apiResponseXml.isEmpty()) {
                throw new BillAvenueException("Empty response received from BillAvenue");
            }
            
            log.info("API Response XML length: {}", apiResponseXml.length());
            log.debug("API Response XML (first 200 chars): {}", 
                    apiResponseXml.substring(0, Math.min(200, apiResponseXml.length())));
            
            // Step 7: Parse API response wrapper to extract encrypted data
            BillAvenueApiResponse apiResponse = convertApiResponseFromXml(apiResponseXml);
            
            if (apiResponse.getSuccess() == null || !apiResponse.getSuccess()) {
                throw new BillAvenueException("API returned error: " + apiResponse.getMessage());
            }
            
            String encryptedData = apiResponse.getData();
            if (encryptedData == null || encryptedData.isEmpty()) {
                throw new BillAvenueException("No encrypted data in API response");
            }
            
            log.info("Encrypted data length: {}", encryptedData.length());
            log.debug("Encrypted data (first 100 chars): {}", 
                    encryptedData.substring(0, Math.min(100, encryptedData.length())));
            
            // Step 8: Decrypt the data
            String decryptedResponse = encryptionService.decrypt(
                    encryptedData.trim(),
                    config.getWorkingKey(),
                    config.getIv()
            );
            
            log.info("Response decrypted successfully");
            log.info("Decrypted XML Response:\n{}", decryptedResponse);
            
            // Step 9: Parse XML response
            BillerInfoResponse billerInfoResponse = convertFromXml(decryptedResponse);
            log.info("=== Biller Info Request completed successfully. Response Code: {} ===", 
                    billerInfoResponse.getResponseCode());
            
            return billerInfoResponse;
            
        } catch (RestClientException e) {
            log.error("REST API call failed", e);
            throw new BillAvenueException("Failed to communicate with BillAvenue: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error in getBillerInfo", e);
            throw new BillAvenueException("Failed to fetch biller info: " + e.getMessage());
        }
    }
    
    /**
     * Convert Java object to XML string
     */
    private String convertToXml(BillerInfoRequest request) {
        try {
            JAXBContext context = JAXBContext.newInstance(BillerInfoRequest.class);
            Marshaller marshaller = context.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, false);
            marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");
            
            StringWriter writer = new StringWriter();
            marshaller.marshal(request, writer);
            
            return writer.toString();
            
        } catch (Exception e) {
            log.error("Failed to convert request to XML", e);
            throw new RuntimeException("XML conversion failed", e);
        }
    }
    
    /**
     * Convert XML string to Java object
     */
    private BillerInfoResponse convertFromXml(String xml) {
        try {
            JAXBContext context = JAXBContext.newInstance(BillerInfoResponse.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            
            StringReader reader = new StringReader(xml);
            return (BillerInfoResponse) unmarshaller.unmarshal(reader);
            
        } catch (Exception e) {
            log.error("Failed to parse XML response", e);
            log.error("XML that failed to parse:\n{}", xml);
            throw new RuntimeException("XML parsing failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Convert API response XML to Java object
     */
    private BillAvenueApiResponse convertApiResponseFromXml(String xml) {
        try {
            JAXBContext context = JAXBContext.newInstance(BillAvenueApiResponse.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            
            StringReader reader = new StringReader(xml);
            return (BillAvenueApiResponse) unmarshaller.unmarshal(reader);
            
        } catch (Exception e) {
            log.error("Failed to parse API response XML", e);
            log.error("XML that failed to parse:\n{}", xml);
            throw new RuntimeException("API response XML parsing failed: " + e.getMessage(), e);
        }
    }
}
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
import com.OneIndiaPay.dto.BillAvenueApiResponse;
import com.OneIndiaPay.dto.BillFetchRequest;
import com.OneIndiaPay.dto.BillFetchResponse;
import com.OneIndiaPay.exception.BillAvenueException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class BillFetchService {
    
    private final BillAvenueConfig config;
    private final EncryptionService encryptionService;
    private final RequestIdGenerator requestIdGenerator;
    private final RestTemplate restTemplate;
    
    public BillFetchResponse fetchBill(BillFetchRequest request) {
        
        log.info("=== Starting Bill Fetch Request for Biller ID: {} ===", request.getBillerId());
        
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
            
            String url = config.getBaseUrl() + config.getEndpoints().getBillFetch();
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
            log.debug("Response body (first 100 chars): {}", 
                    responseBody.substring(0, Math.min(100, responseBody.length())));
            
            // Check if response is XML or direct encrypted data
            String encryptedData;
            if (responseBody.trim().startsWith("<")) {
                // Response is XML wrapped
                log.info("Response is XML wrapped, parsing...");
                BillAvenueApiResponse apiResponse = convertApiResponseFromXml(responseBody);
                
                if (apiResponse.getSuccess() == null || !apiResponse.getSuccess()) {
                    throw new BillAvenueException("API error: " + apiResponse.getMessage());
                }
                
                encryptedData = apiResponse.getData();
            } else {
                // Response is direct encrypted data
                log.info("Response is direct encrypted data");
                encryptedData = responseBody.trim();
            }
            
            if (encryptedData == null || encryptedData.isEmpty()) {
                throw new BillAvenueException("No encrypted data in response");
            }
            
            log.info("Encrypted data length: {}", encryptedData.length());
            
            String decryptedResponse = encryptionService.decrypt(
                    encryptedData.trim(),
                    config.getWorkingKey(),
                    config.getIv()
            );
            
            log.info("Response decrypted successfully");
            log.info("Decrypted XML Response:\n{}", decryptedResponse);
            
            BillFetchResponse billFetchResponse = convertFromXml(decryptedResponse);
            billFetchResponse.setRequestId(requestId); // Set the requestId for payment reference
            log.info("=== Bill Fetch completed. Response Code: {} ===", billFetchResponse.getResponseCode());
            
            return billFetchResponse;
            
        } catch (Exception e) {
            log.error("Error in fetchBill", e);
            throw new BillAvenueException("Failed to fetch bill: " + e.getMessage());
        }
    }
    
    private String convertToXml(BillFetchRequest request) {
        try {
            JAXBContext context = JAXBContext.newInstance(BillFetchRequest.class);
            Marshaller marshaller = context.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, false);
            marshaller.setProperty(Marshaller.JAXB_FRAGMENT, true); // Remove XML declaration
            marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");
            
            StringWriter writer = new StringWriter();
            marshaller.marshal(request, writer);
            
            return writer.toString();
            
        } catch (Exception e) {
            log.error("Failed to convert request to XML", e);
            throw new RuntimeException("XML conversion failed", e);
        }
    }
    
    private BillFetchResponse convertFromXml(String xml) {
        try {
            JAXBContext context = JAXBContext.newInstance(BillFetchResponse.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            
            StringReader reader = new StringReader(xml);
            return (BillFetchResponse) unmarshaller.unmarshal(reader);
            
        } catch (Exception e) {
            log.error("Failed to parse XML response", e);
            log.error("XML that failed to parse:\n{}", xml);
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
            log.error("XML that failed to parse:\n{}", xml);
            throw new RuntimeException("API response XML parsing failed: " + e.getMessage(), e);
        }
    }
}

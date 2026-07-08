package com.OneIndiaPay.Service;

import java.io.StringReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.OneIndiaPay.config.BillAvenueConfig;
import com.OneIndiaPay.dto.BillAvenueApiResponse;
import com.OneIndiaPay.dto.BillFetchRequest;
import com.OneIndiaPay.dto.BillFetchResponse;
import com.OneIndiaPay.entity.*;
import com.OneIndiaPay.exception.BillAvenueException;
import com.OneIndiaPay.repository.BillFetchRepository;
import com.OneIndiaPay.repository.BillerInfoRepository;
import com.OneIndiaPay.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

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
    private final BillerInfoRepository billerInfoRepository;
    private final BillFetchRepository billFetchRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    
    public BillFetchResponse fetchBill(BillFetchRequest request) {
        
        log.info("=== Starting Bill Fetch Request for Biller ID: {} ===", request.getBillerId());
        
        // Fetch biller info to get billerAdhoc and validate input params
        Optional<BillerInfo> billerInfoOpt = billerInfoRepository.findById(request.getBillerId());
        if (billerInfoOpt.isEmpty()) {
            log.warn("Biller info not found for billerId: {}, setting billerAdhoc to false", request.getBillerId());
        }
        
        // Set default values
        if (request.getAgentId() == null || request.getAgentId().isEmpty()) {
            request.setAgentId("CC01CC01513515340681");
        }
        
        // Set initChannel to AGT for physical agent
        if (request.getAgentDeviceInfo() == null) {
            request.setAgentDeviceInfo(new BillFetchRequest.AgentDeviceInfo());
        }
        request.getAgentDeviceInfo().setInitChannel("AGT");
        
        // Set default IP and MAC if not provided
        if (request.getAgentDeviceInfo().getIp() == null || request.getAgentDeviceInfo().getIp().isEmpty()) {
            request.getAgentDeviceInfo().setIp("192.168.2.183");
        }
        if (request.getAgentDeviceInfo().getMac() == null || request.getAgentDeviceInfo().getMac().isEmpty()) {
            request.getAgentDeviceInfo().setMac("01-23-45-67-89-ab");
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
            billFetchResponse.setRequestId(requestId);
            log.info("=== Bill Fetch completed. Response Code: {} ===", billFetchResponse.getResponseCode());
            
            // Save bill fetch data to database
            saveBillFetchToDatabase(request, billFetchResponse, requestId, decryptedResponse, billerInfoOpt.orElse(null));
            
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
    
    /**
     * Save bill fetch data to database
     */
    private void saveBillFetchToDatabase(BillFetchRequest request, BillFetchResponse response, 
                                         String requestId, String rawXml, BillerInfo billerInfo) {
        try {
            // Get current user
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                log.warn("No authenticated user found, skipping bill fetch save");
                return;
            }
            
            String email = authentication.getName();
            Optional<User> userOpt = userRepository.findByEmail(email);
            if (userOpt.isEmpty()) {
                log.warn("User not found for email: {}", email);
                return;
            }
            
            User user = userOpt.get();
            
            BillFetch billFetch = new BillFetch();
            billFetch.setUser(user);
            billFetch.setBillerId(request.getBillerId());
            billFetch.setBillerName(billerInfo != null ? billerInfo.getBillerName() : null);
            billFetch.setResponseCode(response.getResponseCode());
            billFetch.setRequestId(requestId);
            billFetch.setRawResponse(rawXml);
            
            // Save input params
            if (request.getInputParams() != null && request.getInputParams().getInput() != null) {
                List<BillFetchInputParam> inputParams = new ArrayList<>();
                for (BillFetchRequest.Input input : request.getInputParams().getInput()) {
                    BillFetchInputParam param = new BillFetchInputParam();
                    param.setBillFetch(billFetch);
                    param.setParamName(input.getParamName());
                    param.setParamValue(input.getParamValue());
                    inputParams.add(param);
                }
                billFetch.setInputParams(inputParams);
            }
            
            // Save biller response
            if (response.getBillerResponse() != null) {
                BillerResponse billerResponse = new BillerResponse();
                billerResponse.setBillFetch(billFetch);
                billerResponse.setBillAmount(response.getBillerResponse().getBillAmount());
                billerResponse.setBillNumber(response.getBillerResponse().getBillNumber());
                billerResponse.setBillDate(response.getBillerResponse().getBillDate());
                billerResponse.setBillPeriod(response.getBillerResponse().getBillPeriod());
                billerResponse.setCustomerName(response.getBillerResponse().getCustomerName());
                billerResponse.setDueDate(response.getBillerResponse().getDueDate());
                
                if (response.getBillerResponse().getAmountOptions() != null) {
                    billerResponse.setAmountOptions(objectMapper.writeValueAsString(response.getBillerResponse().getAmountOptions()));
                }
                
                billFetch.setBillerResponse(billerResponse);
            }
            
            // Save additional info as JSON
            if (response.getAdditionalInfo() != null) {
                billFetch.setAdditionalInfo(objectMapper.writeValueAsString(response.getAdditionalInfo()));
            }
            
            billFetchRepository.save(billFetch);
            log.info("Bill fetch data saved to database for user: {}, billerId: {}", user.getEmail(), request.getBillerId());
        } catch (Exception e) {
            log.error("Failed to save bill fetch data to database", e);
        }
    }
}

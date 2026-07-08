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
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.OneIndiaPay.config.BillAvenueConfig;
import com.OneIndiaPay.dto.BillAvenueApiResponse;
import com.OneIndiaPay.dto.BillerInfoRequest;
import com.OneIndiaPay.dto.BillerInfoResponse;
import com.OneIndiaPay.dto.BillerSummary;
import com.OneIndiaPay.entity.BillerInfo;
import com.OneIndiaPay.entity.BillerInputParam;
import com.OneIndiaPay.entity.BillerPaymentChannel;
import com.OneIndiaPay.entity.BillerPaymentMode;
import com.OneIndiaPay.exception.BillAvenueException;
import com.OneIndiaPay.repository.BillerInfoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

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
    private final BillerInfoRepository billerInfoRepository;
    private final ObjectMapper objectMapper;
    
    /**
     * Fetch biller information from BillAvenue or database cache
     */
    public BillerInfoResponse getBillerInfo(String billerId) {
        
        log.info("=== Starting Biller Info Request for Biller ID: {} ===", billerId);
        
        // Check database cache first
        Optional<BillerInfo> cachedBiller = billerInfoRepository.findByBillerId(billerId);
        if (cachedBiller.isPresent()) {
            log.info("Biller info found in database cache for billerId: {}", billerId);
            return convertEntityToResponse(cachedBiller.get());
        }
        
        log.info("Biller info not in cache, fetching from BillAvenue API...");
        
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
            
            // Step 4: Build API URL with query parameters
            String url = config.getBaseUrl() + config.getEndpoints().getBillerInfo() 
                    + "?accessCode=" + config.getAccessCode()
                    + "&requestId=" + requestId
                    + "&ver=1.0"
                    + "&instituteId=" + config.getInstituteId();
            log.info("API URL: {}", url);
            
            // Step 5: Send encrypted request as raw body
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            
            HttpEntity<String> entity = new HttpEntity<>(encryptedRequest, headers);
            
            log.info("Sending POST request to BillAvenue with encRequest as raw body...");
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            
            log.info("Response received. Status: {}", response.getStatusCode());
            
            // Step 6: Get API response
            String responseBody = response.getBody();
            if (responseBody == null || responseBody.isEmpty()) {
                throw new BillAvenueException("Empty response received from BillAvenue");
            }
            
            log.info("Response body length: {}", responseBody.length());
            log.debug("Response body (first 100 chars): {}", 
                    responseBody.substring(0, Math.min(100, responseBody.length())));
            
            // Step 7: Check if response is XML wrapped or direct encrypted data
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
                // Response is direct encrypted data (hex)
                log.info("Response is direct encrypted data");
                encryptedData = responseBody.trim();
            }
            
            if (encryptedData == null || encryptedData.isEmpty()) {
                throw new BillAvenueException("No encrypted data in response");
            }
            
            log.info("Encrypted data length: {}", encryptedData.length());
            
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
            
            // DO NOT save to database - only GET for checking
            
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
    
    /**
     * Save biller info to database
     */
    private void saveBillerInfoToDatabase(BillerInfoResponse response, String rawXml) {
        try {
            if (response.getBiller() == null || response.getBiller().isEmpty()) {
                log.warn("No biller data to save");
                return;
            }
            
            BillerInfoResponse.Biller billerData = response.getBiller().get(0);
            
            BillerInfo entity = new BillerInfo();
            entity.setBillerId(billerData.getBillerId());
            entity.setBillerName(billerData.getBillerName());
            entity.setBillerAliasName(billerData.getBillerAliasName());
            entity.setBillerCategory(billerData.getBillerCategory());
            entity.setBillerAdhoc(billerData.getBillerAdhoc());
            entity.setBillerCoverage(billerData.getBillerCoverage());
            entity.setBillerFetchRequirement(billerData.getBillerFetchRequiremet());
            entity.setBillerPaymentExactness(billerData.getBillerPaymentExactness());
            entity.setBillerSupportBillValidation(billerData.getBillerSupportBillValidation());
            entity.setBillerAmountOptions(billerData.getBillerAmountOptions());
            entity.setRechargeAmountInValidationRequest(billerData.getRechargeAmountInValidationRequest());
            entity.setSupportPendingStatus("Yes".equalsIgnoreCase(billerData.getSupportPendingStatus()));
            entity.setSupportDeemed("Yes".equalsIgnoreCase(billerData.getSupportDeemed()));
            entity.setBillerTimeout(billerData.getBillerTimeout());
            entity.setBillerAdditionalInfo(billerData.getBillerAdditionalInfo());
            entity.setPlanMdmRequirement(billerData.getPlanMdmRequirement());
            entity.setBillerResponseType(billerData.getBillerResponseType());
            entity.setBillerStatus(billerData.getBillerStatus());
            entity.setRawResponse(rawXml);
            
            // Save input params
            if (billerData.getBillerInputParams() != null && billerData.getBillerInputParams().getParamInfo() != null) {
                List<BillerInputParam> inputParams = new ArrayList<>();
                for (BillerInfoResponse.ParamInfo param : billerData.getBillerInputParams().getParamInfo()) {
                    BillerInputParam inputParam = new BillerInputParam();
                    inputParam.setBillerInfo(entity);
                    inputParam.setParamName(param.getParamName());
                    inputParam.setDataType(param.getDataType());
                    inputParam.setIsOptional(param.getIsOptional());
                    inputParam.setMinLength(param.getMinLength());
                    inputParam.setMaxLength(param.getMaxLength());
                    inputParam.setVisibility(param.getVisibility());
                    inputParams.add(inputParam);
                }
                entity.setBillerInputParams(inputParams);
            }
            
            // Save payment modes
            if (billerData.getBillerPaymentModes() != null && billerData.getBillerPaymentModes().getPaymentModeInfo() != null) {
                List<BillerPaymentMode> paymentModes = new ArrayList<>();
                for (BillerInfoResponse.PaymentModeInfo mode : billerData.getBillerPaymentModes().getPaymentModeInfo()) {
                    BillerPaymentMode paymentMode = new BillerPaymentMode();
                    paymentMode.setBillerInfo(entity);
                    paymentMode.setPaymentModeName(mode.getPaymentMode());
                    paymentMode.setMinAmount(mode.getMinAmount());
                    paymentMode.setMaxAmount(mode.getMaxAmount());
                    paymentModes.add(paymentMode);
                }
                entity.setBillerPaymentModes(paymentModes);
            }
            
            // Save payment channels
            if (billerData.getBillerPaymentChannels() != null && billerData.getBillerPaymentChannels().getPaymentChannelInfo() != null) {
                List<BillerPaymentChannel> paymentChannels = new ArrayList<>();
                for (BillerInfoResponse.PaymentChannelInfo channel : billerData.getBillerPaymentChannels().getPaymentChannelInfo()) {
                    BillerPaymentChannel paymentChannel = new BillerPaymentChannel();
                    paymentChannel.setBillerInfo(entity);
                    paymentChannel.setPaymentChannelName(channel.getPaymentChannelName());
                    paymentChannel.setMinAmount(channel.getMinAmount());
                    paymentChannel.setMaxAmount(channel.getMaxAmount());
                    paymentChannels.add(paymentChannel);
                }
                entity.setBillerPaymentChannels(paymentChannels);
            }
            
            // Save additional info payment as JSON
            if (billerData.getBillerAdditionalInfoPayment() != null) {
                entity.setBillerAdditionalInfoPayment(objectMapper.writeValueAsString(billerData.getBillerAdditionalInfoPayment()));
            }
            
            // Save plan additional info as JSON
            if (billerData.getPlanAdditionalInfo() != null) {
                entity.setPlanAdditionalInfo(objectMapper.writeValueAsString(billerData.getPlanAdditionalInfo()));
            }
            
            billerInfoRepository.save(entity);
            log.info("Biller info saved to database for billerId: {}", billerData.getBillerId());
        } catch (Exception e) {
            log.error("Failed to save biller info to database", e);
        }
    }
    
    /**
     * Convert database entity to response DTO
     */
    private BillerInfoResponse convertEntityToResponse(BillerInfo entity) {
        try {
            return convertFromXml(entity.getRawResponse());
        } catch (Exception e) {
            log.error("Failed to convert cached entity to response", e);
            throw new BillAvenueException("Failed to load cached biller info");
        }
    }
    
    /**
     * Delete all biller info from database
     */
    public void deleteAllBillerInfo() {
        log.info("Deleting all biller info from database");
        billerInfoRepository.deleteAll();
        log.info("All biller info deleted successfully");
    }
    
    /**
     * Delete a specific biller by ID
     */
    public void deleteBillerById(String billerId) {
        log.info("Deleting biller info for billerId: {}", billerId);
        
        Optional<BillerInfo> biller = billerInfoRepository.findByBillerId(billerId);
        if (biller.isEmpty()) {
            throw new BillAvenueException("Biller not found with ID: " + billerId);
        }
        
        billerInfoRepository.delete(biller.get());
        log.info("Biller info deleted successfully for billerId: {}", billerId);
    }
    
    /**
     * Add a biller by fetching its info from BillAvenue
     */
    public BillerSummary addBillerInfo(String billerId) {
        log.info("Adding biller info for billerId: {}", billerId);
        
        // Check if biller already exists
        Optional<BillerInfo> existingBiller = billerInfoRepository.findByBillerId(billerId);
        if (existingBiller.isPresent()) {
            throw new BillAvenueException("Biller already exists with ID: " + billerId);
        }
        
        try {
            // Fetch biller info from BillAvenue API
            BillerInfoRequest request = new BillerInfoRequest(billerId);
            String xmlRequest = convertToXml(request);
            
            String encryptedRequest = encryptionService.encrypt(
                    xmlRequest,
                    config.getWorkingKey(),
                    config.getIv()
            );
            
            String requestId = requestIdGenerator.generate();
            
            String url = config.getBaseUrl() + config.getEndpoints().getBillerInfo() 
                    + "?accessCode=" + config.getAccessCode()
                    + "&requestId=" + requestId
                    + "&ver=1.0"
                    + "&instituteId=" + config.getInstituteId();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            HttpEntity<String> entity = new HttpEntity<>(encryptedRequest, headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            String responseBody = response.getBody();
            
            if (responseBody == null || responseBody.isEmpty()) {
                throw new BillAvenueException("Empty response received from BillAvenue");
            }
            
            String encryptedData;
            if (responseBody.trim().startsWith("<")) {
                BillAvenueApiResponse apiResponse = convertApiResponseFromXml(responseBody);
                if (apiResponse.getSuccess() == null || !apiResponse.getSuccess()) {
                    throw new BillAvenueException("API error: " + apiResponse.getMessage());
                }
                encryptedData = apiResponse.getData();
            } else {
                encryptedData = responseBody.trim();
            }
            
            String decryptedResponse = encryptionService.decrypt(
                    encryptedData.trim(),
                    config.getWorkingKey(),
                    config.getIv()
            );
            
            BillerInfoResponse billerInfoResponse = convertFromXml(decryptedResponse);
            
            // Check response code
            if (!"000".equals(billerInfoResponse.getResponseCode())) {
                String errorMsg = "Failed to add biller. Response code: " + billerInfoResponse.getResponseCode();
                if (billerInfoResponse.getErrorInfo() != null && 
                    billerInfoResponse.getErrorInfo().getError() != null && 
                    !billerInfoResponse.getErrorInfo().getError().isEmpty()) {
                    errorMsg += " - " + billerInfoResponse.getErrorInfo().getError().get(0).getErrorMessage();
                }
                throw new BillAvenueException(errorMsg);
            }
            
            // Save to database
            saveBillerInfoToDatabase(billerInfoResponse, decryptedResponse);
            
            // Return summary
            if (billerInfoResponse.getBiller() != null && !billerInfoResponse.getBiller().isEmpty()) {
                BillerInfoResponse.Biller biller = billerInfoResponse.getBiller().get(0);
                return new BillerSummary(
                    biller.getBillerId(),
                    biller.getBillerName(),
                    biller.getBillerCategory()
                );
            }
            
            throw new BillAvenueException("Failed to add biller: No biller data in response");
            
        } catch (BillAvenueException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error adding biller info", e);
            throw new BillAvenueException("Failed to add biller: " + e.getMessage());
        }
    }
    
    /**
     * Get all billers from database
     */
    public List<BillerSummary> getAllBillers() {
        log.info("Fetching all billers from database");
        
        List<BillerInfo> billers = billerInfoRepository.findAll();
        
        return billers.stream()
            .map(biller -> {
                List<BillerSummary.InputParam> inputParams = new ArrayList<>();
                if (biller.getBillerInputParams() != null) {
                    inputParams = biller.getBillerInputParams().stream()
                        .map(param -> new BillerSummary.InputParam(
                            param.getParamName(),
                            param.getDataType(),
                            "true".equalsIgnoreCase(param.getIsOptional()),
                            parseInteger(param.getMinLength()),
                            parseInteger(param.getMaxLength())
                        ))
                        .toList();
                }
                
                return new BillerSummary(
                    biller.getBillerId(),
                    biller.getBillerName(),
                    biller.getBillerCategory(),
                    inputParams
                );
            })
            .toList();
    }
    
    private Integer parseInteger(String value) {
        try {
            return value != null ? Integer.parseInt(value) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
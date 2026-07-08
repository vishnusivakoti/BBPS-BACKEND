package com.OneIndiaPay.Service;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.OneIndiaPay.config.BillAvenueConfig;
import com.OneIndiaPay.dto.BillPaymentRequest;
import com.OneIndiaPay.dto.MnpRequest;
import com.OneIndiaPay.dto.MnpResponse;
import com.OneIndiaPay.dto.PrepaidPaymentRequest;
import com.OneIndiaPay.dto.PrepaidRechargeValidationRequest;
import com.OneIndiaPay.dto.PrepaidRechargeValidationResponse;
import com.OneIndiaPay.dto.RechargePlanRequest;
import com.OneIndiaPay.dto.RechargePlanResponse;
import com.OneIndiaPay.exception.BillAvenueException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PrepaidService {
    
    private final BillAvenueConfig config;
    private final EncryptionService encryptionService;
    private final RequestIdGenerator requestIdGenerator;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    public MnpResponse checkMnp(MnpRequest request) {
        log.info("=== Starting MNP Check for Mobile: {} ===", request.getMobileNo());
        
        try {
            String jsonRequest = objectMapper.writeValueAsString(request);
            log.info("JSON Request: {}", jsonRequest);
            
            String encryptedRequest = encryptionService.encrypt(
                    jsonRequest,
                    config.getWorkingKey(),
                    config.getIv()
            );
            
            String requestId = requestIdGenerator.generate();
            log.info("Generated Request ID: {}", requestId);
            
            String url = config.getBaseUrl() + "/extMnp/mnpRequest/json";
            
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
            
            String responseBody = response.getBody();
            if (responseBody == null || responseBody.isEmpty()) {
                throw new BillAvenueException("Empty response received");
            }
            
            String jsonResponse;
            if (responseBody.trim().startsWith("{")) {
                log.info("Response is plain JSON (not encrypted)");
                jsonResponse = responseBody.trim();
            } else {
                jsonResponse = encryptionService.decrypt(
                        responseBody.trim(),
                        config.getWorkingKey(),
                        config.getIv()
                );
            }
            
            log.info("Response JSON: {}", jsonResponse);
            
            MnpResponse mnpResponse = objectMapper.readValue(jsonResponse, MnpResponse.class);
            log.info("=== MNP Check completed ===");
            
            return mnpResponse;
            
        } catch (Exception e) {
            log.error("Error in checkMnp", e);
            throw new BillAvenueException("Failed to check MNP: " + e.getMessage());
        }
    }
    
    public RechargePlanResponse fetchPlans(RechargePlanRequest request) {
        log.info("=== Fetching Recharge Plans for Biller: {}, Circle: {} ===", 
                request.getBillerId(), request.getCircle());
        
        try {
            String jsonRequest = objectMapper.writeValueAsString(request);
            log.info("JSON Request: {}", jsonRequest);
            
            String encryptedRequest = encryptionService.encrypt(
                    jsonRequest,
                    config.getWorkingKey(),
                    config.getIv()
            );
            
            String requestId = requestIdGenerator.generate();
            log.info("Generated Request ID: {}", requestId);
            
            String url = config.getBaseUrl() + "/extFetchPlans/fetchPlansRequest/json";
            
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
            
            String responseBody = response.getBody();
            if (responseBody == null || responseBody.isEmpty()) {
                throw new BillAvenueException("Empty response received");
            }
            
            String jsonResponse;
            if (responseBody.trim().startsWith("{")) {
                log.info("Response is plain JSON (not encrypted)");
                jsonResponse = responseBody.trim();
            } else {
                jsonResponse = encryptionService.decrypt(
                        responseBody.trim(),
                        config.getWorkingKey(),
                        config.getIv()
                );
            }
            
            log.info("Response JSON: {}", jsonResponse);
            
            RechargePlanResponse planResponse = objectMapper.readValue(jsonResponse, RechargePlanResponse.class);
            log.info("=== Recharge Plans fetched successfully ===");
            
            return planResponse;
            
        } catch (Exception e) {
            log.error("Error in fetchPlans", e);
            throw new BillAvenueException("Failed to fetch plans: " + e.getMessage());
        }
    }
    
    public PrepaidRechargeValidationResponse validateRecharge(PrepaidRechargeValidationRequest request) {
        log.info("=== Validating Prepaid Recharge for Biller: {}, Amount: {} ===", 
                request.getBillerId(), request.getRechargeAmount());
        
        try {
            String jsonRequest = objectMapper.writeValueAsString(request);
            log.info("JSON Request: {}", jsonRequest);
            
            String encryptedRequest = encryptionService.encrypt(
                    jsonRequest,
                    config.getWorkingKey(),
                    config.getIv()
            );
            
            String requestId = requestIdGenerator.generate();
            log.info("Generated Request ID: {}", requestId);
            
            String url = config.getBaseUrl() + "/prepaidRechargeValidation/prepaidRechargeValidationRequest/json";
            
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
            
            String responseBody = response.getBody();
            if (responseBody == null || responseBody.isEmpty()) {
                throw new BillAvenueException("Empty response received");
            }
            
            String jsonResponse;
            if (responseBody.trim().startsWith("{")) {
                log.info("Response is plain JSON (not encrypted)");
                jsonResponse = responseBody.trim();
            } else {
                jsonResponse = encryptionService.decrypt(
                        responseBody.trim(),
                        config.getWorkingKey(),
                        config.getIv()
                );
            }
            
            log.info("Response JSON: {}", jsonResponse);
            
            PrepaidRechargeValidationResponse validationResponse = objectMapper.readValue(jsonResponse, PrepaidRechargeValidationResponse.class);
            log.info("=== Prepaid Recharge Validation completed ===");
            
            return validationResponse;
            
        } catch (Exception e) {
            log.error("Error in validateRecharge", e);
            throw new BillAvenueException("Failed to validate recharge: " + e.getMessage());
        }
    }
    
    public BillPaymentRequest generatePrepaidPaymentRequest(PrepaidPaymentRequest request) {
        log.info("=== Generating Prepaid Payment Request ===");
        
        BillPaymentRequest paymentRequest = new BillPaymentRequest();
        paymentRequest.setAgentId("CC01CC01513515340681");
        paymentRequest.setBillerId(request.getBillerId());
        paymentRequest.setBillerAdhoc(true);
        
        BillPaymentRequest.AgentDeviceInfo deviceInfo = new BillPaymentRequest.AgentDeviceInfo();
        deviceInfo.setInitChannel("AGT");
        deviceInfo.setIp("192.168.2.73");
        deviceInfo.setMac("01-23-45-67-89-ab");
        paymentRequest.setAgentDeviceInfo(deviceInfo);
        
        BillPaymentRequest.AmountInfo amountInfo = new BillPaymentRequest.AmountInfo();
        amountInfo.setAmount(Long.parseLong(request.getAmount()));
        amountInfo.setCurrency(356);
        amountInfo.setCustConvFee(0);
        amountInfo.setCCF1("0");
        amountInfo.setAmountTags(new ArrayList<>());
        paymentRequest.setAmountInfo(amountInfo);
        
        BillPaymentRequest.CustomerInfo customerInfo = new BillPaymentRequest.CustomerInfo();
        customerInfo.setCustomerMobile(request.getCustomerMobile());
        paymentRequest.setCustomerInfo(customerInfo);
        
        List<BillPaymentRequest.Input> inputs = new ArrayList<>();
        BillPaymentRequest.Input mobileInput = new BillPaymentRequest.Input();
        mobileInput.setParamName("Mobile Number");
        mobileInput.setParamValue(request.getMobileNumber());
        inputs.add(mobileInput);
        
        if (request.getCircle() != null && !request.getCircle().isEmpty()) {
            BillPaymentRequest.Input circleInput = new BillPaymentRequest.Input();
            circleInput.setParamName("Circle");
            circleInput.setParamValue(request.getCircle());
            inputs.add(circleInput);
            
            String paymentRefId = java.util.UUID.randomUUID().toString().replace("-", "");
            paymentRequest.setPaymentRefId(paymentRefId);
            log.info("Generated Payment Ref ID: {}", paymentRefId);
        }
        
        if (request.getLocation() != null && !request.getLocation().isEmpty()) {
            BillPaymentRequest.Input locationInput = new BillPaymentRequest.Input();
            locationInput.setParamName("Location");
            locationInput.setParamValue(request.getLocation());
            inputs.add(locationInput);
        }
        
        if (request.getPlanId() != null && !request.getPlanId().isEmpty()) {
            BillPaymentRequest.Input planInput = new BillPaymentRequest.Input();
            planInput.setParamName("Id");
            planInput.setParamValue(request.getPlanId());
            inputs.add(planInput);
        }
        
        BillPaymentRequest.InputParams inputParams = new BillPaymentRequest.InputParams();
        inputParams.setInput(inputs);
        paymentRequest.setInputParams(inputParams);
        
        BillPaymentRequest.PaymentMethod paymentMethod = new BillPaymentRequest.PaymentMethod();
        paymentMethod.setPaymentMode("Cash");
        paymentMethod.setQuickPay("N");
        paymentMethod.setSplitPay("N");
        paymentRequest.setPaymentMethod(paymentMethod);
        
        BillPaymentRequest.PaymentInfo paymentInfo = new BillPaymentRequest.PaymentInfo();
        List<BillPaymentRequest.Info> infoList = new ArrayList<>();
        BillPaymentRequest.Info remarksInfo = new BillPaymentRequest.Info();
        remarksInfo.setInfoName("Remarks");
        remarksInfo.setInfoValue("Received");
        infoList.add(remarksInfo);
        paymentInfo.setInfo(infoList);
        paymentRequest.setPaymentInfo(paymentInfo);
        
        log.info("=== Prepaid Payment Request Generated ===");
        return paymentRequest;
    }
    
}

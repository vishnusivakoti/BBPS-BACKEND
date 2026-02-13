package com.OneIndiaPay.Service;

import com.OneIndiaPay.config.BillAvenueConfig;
import com.OneIndiaPay.dto.BillPaymentResponse;
import com.OneIndiaPay.dto.PrepaidRechargeRequest;
import com.OneIndiaPay.exception.BillAvenueException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PrepaidRechargeJsonService {
    
    private final BillAvenueConfig config;
    private final EncryptionService encryptionService;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    public BillPaymentResponse recharge(PrepaidRechargeRequest request) {
        log.info("=== Starting JSON Prepaid Recharge for mobile: {} ===", request.getMobileNumber());
        
        try {
            Map<String, Object> jsonRequest = buildJsonRequest(request);
            String jsonString = objectMapper.writeValueAsString(jsonRequest);
            log.info("JSON Request: {}", jsonString);
            
            String encryptedRequest = encryptionService.encrypt(jsonString, config.getWorkingKey(), config.getIv());
            log.info("Request encrypted. Length: {}", encryptedRequest.length());
            
            String requestId = UUID.randomUUID().toString().replace("-", "");
            log.info("Request ID: {}", requestId);
            
            String url = config.getBaseUrl() + "/extBillPayCntrl/billPayRequest/json";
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
            
            log.info("Sending POST request...");
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            log.info("Response Status: {}", response.getStatusCode());
            
            String decryptedResponse = encryptionService.decrypt(response.getBody(), config.getWorkingKey(), config.getIv());
            log.info("Decrypted Response: {}", decryptedResponse);
            
            BillPaymentResponse billPaymentResponse = objectMapper.readValue(decryptedResponse, BillPaymentResponse.class);
            
            // Map vErrorRootVO to errorInfo if present
            if (billPaymentResponse.getVErrorRootVO() != null && billPaymentResponse.getErrorInfo() == null) {
                billPaymentResponse.setErrorInfo(billPaymentResponse.getVErrorRootVO());
            }
            
            log.info("=== Recharge completed. Response Code: {} ===", billPaymentResponse.getResponseCode());
            
            return billPaymentResponse;
            
        } catch (Exception e) {
            log.error("Error in prepaid recharge", e);
            throw new BillAvenueException("Failed to process recharge: " + e.getMessage());
        }
    }
    
    private Map<String, Object> buildJsonRequest(PrepaidRechargeRequest request) {
        Map<String, Object> jsonRequest = new LinkedHashMap<>();
        
        jsonRequest.put("agentId", "CC01CC01513515340681");
        jsonRequest.put("billerAdhoc", "true");
        jsonRequest.put("billerId", "OU12ADDN0NAT01");
        
        Map<String, String> deviceInfo = new LinkedHashMap<>();
        deviceInfo.put("initChannel", "AGT");
        deviceInfo.put("ip", "122.169.114.135");
        deviceInfo.put("mac", "40-8D-5C-46-7A-B2");
        jsonRequest.put("agentDeviceInfo", deviceInfo);
        
        Map<String, String> customerInfo = new LinkedHashMap<>();
        customerInfo.put("customerMobile", request.getCustomerMobile());
        jsonRequest.put("customerInfo", customerInfo);
        
        List<Map<String, String>> inputs = new ArrayList<>();
        Map<String, String> mobileInput = new LinkedHashMap<>();
        mobileInput.put("paramName", "Mobile Number");
        mobileInput.put("paramValue", request.getMobileNumber());
        inputs.add(mobileInput);
        
        Map<String, String> locationInput = new LinkedHashMap<>();
        locationInput.put("paramName", "Location");
        locationInput.put("paramValue", request.getCircle());
        inputs.add(locationInput);
        
        Map<String, Object> inputParams = new LinkedHashMap<>();
        inputParams.put("input", inputs);
        jsonRequest.put("inputParams", inputParams);
        
        Map<String, String> amountInfo = new LinkedHashMap<>();
        amountInfo.put("amount", String.valueOf(request.getAmount()));
        amountInfo.put("currency", "356");
        amountInfo.put("custConvFee", "0");
        jsonRequest.put("amountInfo", amountInfo);
        
        Map<String, String> paymentMethod = new LinkedHashMap<>();
        paymentMethod.put("paymentMode", request.getPaymentMode() != null ? request.getPaymentMode() : "Cash");
        paymentMethod.put("quickPay", "Y");
        paymentMethod.put("splitPay", "N");
        jsonRequest.put("paymentMethod", paymentMethod);
        
        List<Map<String, String>> payInfoList = new ArrayList<>();
        Map<String, String> payInfo = new LinkedHashMap<>();
        payInfo.put("infoName", "Remarks");
        payInfo.put("infoValue", "Received");
        payInfoList.add(payInfo);
        
        Map<String, Object> paymentInfo = new LinkedHashMap<>();
        paymentInfo.put("info", payInfoList);
        jsonRequest.put("paymentInfo", paymentInfo);
        
        return jsonRequest;
    }
}

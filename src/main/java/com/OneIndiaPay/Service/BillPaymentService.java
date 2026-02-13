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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.OneIndiaPay.config.BillAvenueConfig;
import com.OneIndiaPay.dto.BillPaymentRequest;
import com.OneIndiaPay.dto.BillPaymentResponse;
import com.OneIndiaPay.entity.Transaction;
import com.OneIndiaPay.entity.User;
import com.OneIndiaPay.exception.BillAvenueException;
import com.OneIndiaPay.repository.TransactionRepository;
import com.OneIndiaPay.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class BillPaymentService {
    
    private final BillAvenueConfig config;
    private final EncryptionService encryptionService;
    private final RequestIdGenerator requestIdGenerator;
    private final RestTemplate restTemplate;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    
    public BillPaymentResponse payBill(BillPaymentRequest request) {
        
        log.info("=== Starting Bill Payment Request for Biller ID: {} ===", request.getBillerId());
        
        try {
            String xmlRequest = convertToXml(request);
            log.info("XML Request created:\n{}", xmlRequest);
            
            String encryptedRequest = encryptionService.encrypt(
                    xmlRequest,
                    config.getWorkingKey(),
                    config.getIv()
            );
            log.info("Request encrypted successfully. Length: {}", encryptedRequest.length());
            
            // Use paymentRefId from request if provided, otherwise generate new one
            String requestId = (request.getPaymentRefId() != null && !request.getPaymentRefId().isEmpty()) 
                    ? request.getPaymentRefId() 
                    : requestIdGenerator.generate();
            log.info("Using Request ID: {}", requestId);
            
            String url = config.getBaseUrl() + config.getEndpoints().getBillPayment();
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
            
            String encryptedData = responseBody.trim().startsWith("<") ? 
                    responseBody : responseBody.trim();
            
            String decryptedResponse = encryptionService.decrypt(
                    encryptedData,
                    config.getWorkingKey(),
                    config.getIv()
            );
            
            log.info("Response decrypted successfully");
            log.info("Decrypted XML Response:\n{}", decryptedResponse);
            
            BillPaymentResponse billPaymentResponse = convertFromXml(decryptedResponse);
            log.info("=== Bill Payment completed. Response Code: {} ===", billPaymentResponse.getResponseCode());
            
            // Save transaction to database
            saveTransaction(request, billPaymentResponse, decryptedResponse);
            
            return billPaymentResponse;
            
        } catch (Exception e) {
            log.error("Error in payBill", e);
            throw new BillAvenueException("Failed to process payment: " + e.getMessage());
        }
    }
    
    private String convertToXml(BillPaymentRequest request) {
        try {
            // Remove null fields for QuickPay
            if ("Y".equals(request.getPaymentMethod().getQuickPay())) {
                request.setBillerResponse(null);
                request.setAdditionalInfo(null);
            }
            
            // Set amountTags to empty string if null for adhoc billers
            if ("true".equals(request.getBillerAdhoc()) && request.getAmountInfo() != null) {
                if (request.getAmountInfo().getAmountTags() == null) {
                    request.getAmountInfo().setAmountTags("");
                }
            }
            
            JAXBContext context = JAXBContext.newInstance(BillPaymentRequest.class);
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
    
    private BillPaymentResponse convertFromXml(String xml) {
        try {
            JAXBContext context = JAXBContext.newInstance(BillPaymentResponse.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            
            StringReader reader = new StringReader(xml);
            return (BillPaymentResponse) unmarshaller.unmarshal(reader);
            
        } catch (Exception e) {
            log.error("Failed to parse XML response", e);
            log.error("XML that failed to parse:\n{}", xml);
            throw new RuntimeException("XML parsing failed: " + e.getMessage(), e);
        }
    }
    
    private void saveTransaction(BillPaymentRequest request, BillPaymentResponse response, String rawResponse) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            User user = userRepository.findByEmail(email).orElse(null);
            
            if (user == null) {
                log.warn("User not found for transaction save");
                return;
            }
            
            Transaction transaction = new Transaction();
            transaction.setUserId(user.getId());
            transaction.setBillerId(request.getBillerId());
            transaction.setBillerName(request.getBillerResponse() != null ? request.getBillerResponse().getCustomerName() : "");
            transaction.setTransactionRefId(response.getTxnRefId() != null ? response.getTxnRefId() : "");
            transaction.setRequestId(request.getPaymentRefId() != null ? request.getPaymentRefId() : "");
            transaction.setAmount(request.getAmountInfo() != null ? request.getAmountInfo().getAmount() : "0");
            transaction.setCustomerMobile(request.getCustomerInfo() != null ? request.getCustomerInfo().getCustomerMobile() : "");
            transaction.setConsumerNumber(request.getInputParams() != null && !request.getInputParams().getInput().isEmpty() 
                ? request.getInputParams().getInput().get(0).getParamValue() : "");
            transaction.setBillNumber(request.getBillerResponse() != null ? request.getBillerResponse().getBillNumber() : "");
            transaction.setPaymentMode(request.getPaymentMethod() != null ? request.getPaymentMethod().getPaymentMode() : "Cash");
            transaction.setPaymentChannel(request.getAgentDeviceInfo() != null ? request.getAgentDeviceInfo().getInitChannel() : "AGT");
            transaction.setStatus("000".equals(response.getResponseCode()) ? "SUCCESS" : "FAILED");
            transaction.setResponseCode(response.getResponseCode());
            transaction.setResponseMessage(response.getResponseReason());
            transaction.setPaymentResponse(rawResponse);
            
            transactionRepository.save(transaction);
            log.info("Transaction saved successfully for user: {}", user.getId());
        } catch (Exception e) {
            log.error("Failed to save transaction", e);
        }
    }
}

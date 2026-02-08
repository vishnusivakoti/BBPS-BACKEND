package com.OneIndiaPay.Service;


import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.OneIndiaPay.config.BillAvenueConfig;
import com.OneIndiaPay.dto.BillPaymentRequest;
import com.OneIndiaPay.dto.BillPaymentResponse;
import com.OneIndiaPay.dto.BillerInfoRequest;
import com.OneIndiaPay.util.XmlUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class BillAvenueService {
    
    private final BillAvenueConfig config;
    private final EncryptionService encryptionService;
    private final RequestIdGenerator requestIdGenerator;
    private final RestTemplate restTemplate;
    
    /**
     * Fetch Biller Information
     */
    public String getBillerInfo(String billerId) {
        try {
            // 1. Create request object
            BillerInfoRequest request = new BillerInfoRequest(billerId);
            
            // 2. Convert to XML
            String xmlRequest = XmlUtil.toXml(request);
            log.info("XML Request: {}", xmlRequest);
            
            // 3. Encrypt the XML
            String encryptedRequest = encryptionService.encrypt(
                xmlRequest, 
                config.getWorkingKey(), 
                config.getIv()
            );
            log.info("Encrypted Request: {}", encryptedRequest);
            
            // 4. Generate Request ID
            String requestId = requestIdGenerator.generate();
            
            // 5. Prepare URL with parameters
            String url = String.format(
                "%s/extMdmCntrl/mdmRequestNew/xml?accessCode=%s&encRequest=%s&requestId=%s&ver=1.0&instituteId=%s",
                config.getBaseUrl(),
                config.getAccessCode(),
                encryptedRequest,
                requestId,
                config.getInstituteId()
            );
            
            // 6. Make API call
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                String.class
            );
            
            // 7. Decrypt response
            String encryptedResponse = response.getBody();
            log.info("Encrypted Response: {}", encryptedResponse);
            
            String decryptedResponse = encryptionService.decrypt(
                encryptedResponse,
                config.getWorkingKey(),
                config.getIv()
            );
            log.info("Decrypted Response: {}", decryptedResponse);
            
            return decryptedResponse;
            
        } catch (Exception e) {
            log.error("Error fetching biller info", e);
            throw new RuntimeException("Failed to fetch biller info", e);
        }
    }
    
    /**
     * Process Bill Payment
     */
    public BillPaymentResponse processBillPayment(BillPaymentRequest paymentRequest) {
        try {
            // 1. Convert request to XML
            String xmlRequest = XmlUtil.toXml(paymentRequest);
            log.info("Payment XML Request: {}", xmlRequest);
            
            // 2. Encrypt the XML
            String encryptedRequest = encryptionService.encrypt(
                xmlRequest,
                config.getWorkingKey(),
                config.getIv()
            );
            
            // 3. Generate Request ID
            String requestId = requestIdGenerator.generate();
            
            // 4. Prepare form data for POST
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("accessCode", config.getAccessCode());
            formData.add("encRequest", encryptedRequest);
            formData.add("requestId", requestId);
            formData.add("ver", "1.0");
            formData.add("instituteId", config.getInstituteId());
            
            // 5. Prepare headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(formData, headers);
            
            // 6. Make API call
            String url = config.getBaseUrl() + "/extBillPayCntrl/billPayRequest/xml";
            
            ResponseEntity<String> response = restTemplate.postForEntity(
                url,
                entity,
                String.class
            );
            
            // 7. Decrypt response
            String encryptedResponse = response.getBody();
            String decryptedResponse = encryptionService.decrypt(
                encryptedResponse,
                config.getWorkingKey(),
                config.getIv()
            );
            
            log.info("Decrypted Payment Response: {}", decryptedResponse);
            
            // 8. Parse XML response to object
            return XmlUtil.fromXml(decryptedResponse, BillPaymentResponse.class);
            
        } catch (Exception e) {
            log.error("Error processing bill payment", e);
            throw new RuntimeException("Failed to process bill payment", e);
        }
    }
    
    /**
     * Check Transaction Status
     */
    public String checkTransactionStatus(String txnRefId) {
        try {
            // Create status check request XML
            String xmlRequest = String.format(
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<transactionStatusReq>" +
                "<trackType>TRANS_REF_ID</trackType>" +
                "<trackValue>%s</trackValue>" +
                "</transactionStatusReq>",
                txnRefId
            );
            
            String encryptedRequest = encryptionService.encrypt(
                xmlRequest,
                config.getWorkingKey(),
                config.getIv()
            );
            
            String requestId = requestIdGenerator.generate();
            
            String url = String.format(
                "%s/transactionStatus/fetchInfo/xml?accessCode=%s&encRequest=%s&requestId=%s&ver=1.0&instituteId=%s",
                config.getBaseUrl(),
                config.getAccessCode(),
                encryptedRequest,
                requestId,
                config.getInstituteId()
            );
            
            HttpHeaders headers = new HttpHeaders();
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                String.class
            );
            
            String decryptedResponse = encryptionService.decrypt(
                response.getBody(),
                config.getWorkingKey(),
                config.getIv()
            );
            
            return decryptedResponse;
            
        } catch (Exception e) {
            log.error("Error checking transaction status", e);
            throw new RuntimeException("Failed to check transaction status", e);
        }
    }
}
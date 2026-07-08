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
import com.OneIndiaPay.dto.*;
import com.OneIndiaPay.entity.Complaint;
import com.OneIndiaPay.exception.BillAvenueException;
import com.OneIndiaPay.repository.ComplaintRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintService {
    
    private final BillAvenueConfig config;
    private final EncryptionService encryptionService;
    private final RequestIdGenerator requestIdGenerator;
    private final RestTemplate restTemplate;
    private final SmsService smsService;
    private final ComplaintRepository complaintRepository;
    
    public ComplaintRegistrationResponse registerComplaint(ComplaintRegistrationRequest request) {
        
        log.info("=== Starting Complaint Registration for txnRefId: {} ===", request.getTxnRefId());
        
        try {
            String xmlRequest = convertToXml(request, ComplaintRegistrationRequest.class);
            log.info("XML Request created:\n{}", xmlRequest);
            
            String encryptedRequest = encryptionService.encrypt(
                    xmlRequest,
                    config.getWorkingKey(),
                    config.getIv()
            );
            
            String requestId = requestIdGenerator.generate();
            String url = config.getBaseUrl() + "/extComplaints/register/xml";
            
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("accessCode", config.getAccessCode());
            formData.add("encRequest", encryptedRequest);
            formData.add("requestId", requestId);
            formData.add("ver", "2.0");
            formData.add("instituteId", config.getInstituteId());
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(formData, headers);
            
            log.info("Sending POST request to BillAvenue...");
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            
            String decryptedResponse = encryptionService.decrypt(
                    response.getBody().trim(),
                    config.getWorkingKey(),
                    config.getIv()
            );
            
            log.info("Decrypted XML Response:\n{}", decryptedResponse);
            
            ComplaintRegistrationResponse regResponse = convertFromXml(decryptedResponse, ComplaintRegistrationResponse.class);
            log.info("=== Complaint Registration completed. Complaint ID: {} ===", regResponse.getComplaintId());
            
            // Send SMS for successful complaint registration
            if (regResponse.getComplaintId() != null && !regResponse.getComplaintId().isEmpty()) {
                saveComplaintToDatabase(request, regResponse);
                sendComplaintRegistrationSms(request, regResponse);
            }
            
            return regResponse;
            
        } catch (Exception e) {
            log.error("Error in registerComplaint", e);
            throw new BillAvenueException("Failed to register complaint: " + e.getMessage());
        }
    }
    
    public ComplaintTrackingResponse trackComplaint(ComplaintTrackingRequest request) {
        
        log.info("=== Starting Complaint Tracking for complaintId: {} ===", request.getComplaintId());
        
        try {
            String xmlRequest = convertToXml(request, ComplaintTrackingRequest.class);
            log.info("XML Request created:\n{}", xmlRequest);
            
            String encryptedRequest = encryptionService.encrypt(
                    xmlRequest,
                    config.getWorkingKey(),
                    config.getIv()
            );
            
            String requestId = requestIdGenerator.generate();
            String url = config.getBaseUrl() + "/extComplaints/track/xml";
            
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("accessCode", config.getAccessCode());
            formData.add("encRequest", encryptedRequest);
            formData.add("requestId", requestId);
            formData.add("ver", "2.0");
            formData.add("instituteId", config.getInstituteId());
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(formData, headers);
            
            log.info("Sending POST request to BillAvenue...");
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            
            String decryptedResponse = encryptionService.decrypt(
                    response.getBody().trim(),
                    config.getWorkingKey(),
                    config.getIv()
            );
            
            log.info("Decrypted XML Response:\n{}", decryptedResponse);
            
            ComplaintTrackingResponse trackResponse = convertFromXml(decryptedResponse, ComplaintTrackingResponse.class);
            log.info("=== Complaint Tracking completed. Status: {} ===", trackResponse.getComplaintStatus());
            
            return trackResponse;
            
        } catch (Exception e) {
            log.error("Error in trackComplaint", e);
            throw new BillAvenueException("Failed to track complaint: " + e.getMessage());
        }
    }
    
    private <T> String convertToXml(T request, Class<T> clazz) {
        try {
            JAXBContext context = JAXBContext.newInstance(clazz);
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
    
    private <T> T convertFromXml(String xml, Class<T> clazz) {
        try {
            JAXBContext context = JAXBContext.newInstance(clazz);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            
            StringReader reader = new StringReader(xml);
            return clazz.cast(unmarshaller.unmarshal(reader));
            
        } catch (Exception e) {
            log.error("Failed to parse XML response", e);
            throw new RuntimeException("XML parsing failed: " + e.getMessage(), e);
        }
    }
    
    private void sendComplaintRegistrationSms(ComplaintRegistrationRequest request, ComplaintRegistrationResponse response) {
        try {
            if (request.getCustomerMobile() != null && !request.getCustomerMobile().isEmpty()) {
                smsService.sendComplaintRegistrationSms(request.getCustomerMobile(), request.getTxnRefId(), response.getComplaintId());
            }
        } catch (Exception e) {
            log.error("Failed to send complaint registration SMS", e);
        }
    }
    
    private void saveComplaintToDatabase(ComplaintRegistrationRequest request, ComplaintRegistrationResponse response) {
        try {
            Complaint complaint = new Complaint();
            complaint.setComplaintId(response.getComplaintId());
            complaint.setComplaintType(request.getComplaintType());
            complaint.setTxnRefId(request.getTxnRefId());
            complaint.setComplaintDesc(request.getComplaintDesc());
            complaint.setComplaintDisposition(request.getComplaintDisposition());
            complaint.setCustomerMobile(request.getCustomerMobile());
            complaint.setFromDate(request.getFromDate());
            complaint.setToDate(request.getToDate());
            complaint.setStatus(Complaint.ComplaintStatus.PENDING);
            
            complaintRepository.save(complaint);
            log.info("Complaint saved to database: {}", complaint.getComplaintId());
        } catch (Exception e) {
            log.error("Failed to save complaint to database", e);
        }
    }
    }

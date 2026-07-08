package com.OneIndiaPay.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.OneIndiaPay.Service.ComplaintService;
import com.OneIndiaPay.dto.*;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/billavenue/complaints")
@RequiredArgsConstructor
public class ComplaintController {
    
    private final ComplaintService complaintService;
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<ComplaintRegistrationResponse>> registerComplaint(
            @RequestBody ComplaintRegistrationRequest request) {
        log.info("API Request: POST /register for txnRefId: {}", request.getTxnRefId());
        
        try {
            ComplaintRegistrationResponse response = complaintService.registerComplaint(request);
            return ResponseEntity.ok(ApiResponse.success("Complaint registered successfully", response));
        } catch (Exception e) {
            log.error("Error registering complaint", e);
            return ResponseEntity.ok(ApiResponse.error("Failed to register complaint", e.getMessage()));
        }
    }
    
    @PostMapping("/track")
    public ResponseEntity<ApiResponse<ComplaintTrackingResponse>> trackComplaint(@RequestBody ComplaintTrackingRequest request) {
        log.info("API Request: POST /track for complaintId: {}", request.getComplaintId());
        
        try {
            ComplaintTrackingResponse response = complaintService.trackComplaint(request);
            return ResponseEntity.ok(ApiResponse.success("Complaint status retrieved successfully", response));
        } catch (Exception e) {
            log.error("Error tracking complaint", e);
            return ResponseEntity.ok(ApiResponse.error("Failed to track complaint", e.getMessage()));
        }
    }
    
    @GetMapping("/track/{complaintId}")
    public ResponseEntity<ApiResponse<ComplaintTrackingResponse>> trackComplaintByPath(@PathVariable String complaintId) {
        log.info("API Request: GET /track/{}", complaintId);
        
        try {
            ComplaintTrackingRequest request = new ComplaintTrackingRequest();
            request.setComplaintId(complaintId);
            
            ComplaintTrackingResponse response = complaintService.trackComplaint(request);
            return ResponseEntity.ok(ApiResponse.success("Complaint status retrieved successfully", response));
        } catch (Exception e) {
            log.error("Error tracking complaint", e);
            return ResponseEntity.ok(ApiResponse.error("Failed to track complaint", e.getMessage()));
        }
    }
}

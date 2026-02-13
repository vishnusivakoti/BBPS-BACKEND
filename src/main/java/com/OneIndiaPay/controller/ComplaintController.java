package com.OneIndiaPay.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.OneIndiaPay.Service.ComplaintService;
import com.OneIndiaPay.dto.*;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/billavenue")
@RequiredArgsConstructor
public class ComplaintController {
    
    private final ComplaintService complaintService;
    
    @PostMapping("/complaint/register")
    public ResponseEntity<ApiResponse<ComplaintRegistrationResponse>> registerComplaint(@RequestBody ComplaintRegistrationRequest request) {
        log.info("API Request: POST /complaint/register for txnRefId: {}", request.getTxnRefId());
        
        ComplaintRegistrationResponse response = complaintService.registerComplaint(request);
        
        return ResponseEntity.ok(ApiResponse.success("Complaint registered successfully", response));
    }
    
    @PostMapping("/complaint/track")
    public ResponseEntity<ApiResponse<ComplaintTrackingResponse>> trackComplaint(@RequestBody ComplaintTrackingRequest request) {
        log.info("API Request: POST /complaint/track for complaintId: {}", request.getComplaintId());
        
        ComplaintTrackingResponse response = complaintService.trackComplaint(request);
        
        return ResponseEntity.ok(ApiResponse.success("Complaint status retrieved successfully", response));
    }
    
    @GetMapping("/complaint/track/{complaintId}")
    public ResponseEntity<ApiResponse<ComplaintTrackingResponse>> trackComplaintByPath(@PathVariable String complaintId) {
        log.info("API Request: GET /complaint/track/{}", complaintId);
        
        ComplaintTrackingRequest request = new ComplaintTrackingRequest();
        request.setComplaintId(complaintId);
        
        ComplaintTrackingResponse response = complaintService.trackComplaint(request);
        
        return ResponseEntity.ok(ApiResponse.success("Complaint status retrieved successfully", response));
    }
}

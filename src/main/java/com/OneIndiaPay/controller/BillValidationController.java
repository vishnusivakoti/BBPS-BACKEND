package com.OneIndiaPay.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.OneIndiaPay.Service.BillValidationService;
import com.OneIndiaPay.dto.ApiResponse;
import com.OneIndiaPay.dto.BillValidationRequest;
import com.OneIndiaPay.dto.BillValidationResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/billavenue")
@RequiredArgsConstructor
public class BillValidationController {
    
    private final BillValidationService billValidationService;
    
    @PostMapping("/bill-validation")
    public ResponseEntity<ApiResponse<BillValidationResponse>> validateBill(
            @RequestBody BillValidationRequest request) {
        
        log.info("API Request: POST /bill-validation for billerId: {}", request.getBillerId());
        
        try {
            BillValidationResponse response = billValidationService.validateBill(request);
            
            return ResponseEntity.ok(ApiResponse.success("Bill validation completed successfully", response));
                    
        } catch (Exception e) {
            log.error("Error in bill validation", e);
            return ResponseEntity.ok(ApiResponse.error("Bill validation failed", e.getMessage()));
        }
    }
}

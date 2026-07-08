package com.OneIndiaPay.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.OneIndiaPay.Service.PrepaidService;
import com.OneIndiaPay.dto.ApiResponse;
import com.OneIndiaPay.dto.BillPaymentRequest;
import com.OneIndiaPay.dto.MnpRequest;
import com.OneIndiaPay.dto.MnpResponse;
import com.OneIndiaPay.dto.PrepaidPaymentRequest;
import com.OneIndiaPay.dto.PrepaidRechargeValidationRequest;
import com.OneIndiaPay.dto.PrepaidRechargeValidationResponse;
import com.OneIndiaPay.dto.RechargePlanRequest;
import com.OneIndiaPay.dto.RechargePlanResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/billavenue/prepaid")
@RequiredArgsConstructor
public class PrepaidController {
    
    private final PrepaidService prepaidService;
    
    @PostMapping("/mnp")
    public ResponseEntity<ApiResponse<MnpResponse>> checkMnp(@RequestBody MnpRequest request) {
        log.info("API Request: POST /mnp for mobile: {}", request.getMobileNo());
        
        try {
            MnpResponse response = prepaidService.checkMnp(request);
            return ResponseEntity.ok(ApiResponse.success("MNP check completed successfully", response));
        } catch (Exception e) {
            log.error("Error in MNP check", e);
            return ResponseEntity.ok(ApiResponse.error("MNP check failed", e.getMessage()));
        }
    }
    
    @PostMapping("/plans")
    public ResponseEntity<ApiResponse<RechargePlanResponse>> fetchPlans(@RequestBody RechargePlanRequest request) {
        log.info("API Request: POST /plans for biller: {}, circle: {}", 
                request.getBillerId(), request.getCircle());
        
        try {
            RechargePlanResponse response = prepaidService.fetchPlans(request);
            return ResponseEntity.ok(ApiResponse.success("Recharge plans fetched successfully", response));
        } catch (Exception e) {
            log.error("Error in fetching plans", e);
            return ResponseEntity.ok(ApiResponse.error("Failed to fetch plans", e.getMessage()));
        }
    }
    
    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<PrepaidRechargeValidationResponse>> validateRecharge(
            @RequestBody PrepaidRechargeValidationRequest request) {
        log.info("API Request: POST /validate for biller: {}, amount: {}", 
                request.getBillerId(), request.getRechargeAmount());
        
        try {
            PrepaidRechargeValidationResponse response = prepaidService.validateRecharge(request);
            return ResponseEntity.ok(ApiResponse.success("Recharge validation completed successfully", response));
        } catch (Exception e) {
            log.error("Error in recharge validation", e);
            return ResponseEntity.ok(ApiResponse.error("Failed to validate recharge", e.getMessage()));
        }
    }
    
    @PostMapping("/payment-request")
    public ResponseEntity<ApiResponse<BillPaymentRequest>> generatePrepaidPaymentRequest(
            @RequestBody PrepaidPaymentRequest request) {
        log.info("API Request: POST /payment-request for biller: {}, mobile: {}", 
                request.getBillerId(), request.getMobileNumber());
        
        try {
            BillPaymentRequest paymentRequest = prepaidService.generatePrepaidPaymentRequest(request);
            return ResponseEntity.ok(ApiResponse.success("Payment request generated successfully", paymentRequest));
        } catch (Exception e) {
            log.error("Error generating payment request", e);
            return ResponseEntity.ok(ApiResponse.error("Failed to generate payment request", e.getMessage()));
        }
    }
}

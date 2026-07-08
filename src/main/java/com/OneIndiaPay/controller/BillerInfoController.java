package com.OneIndiaPay.controller;


import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.OneIndiaPay.Service.BillerInfoService;
import com.OneIndiaPay.dto.ApiResponse;
import com.OneIndiaPay.dto.BillerInfoResponse;
import com.OneIndiaPay.dto.BillerSummary;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.Data;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/billavenue")
@RequiredArgsConstructor
@Validated
public class BillerInfoController {
    
    private final BillerInfoService billerInfoService;
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(
                ApiResponse.success("BillAvenue Integration Service is running")
        );
    }
    
    /**
     * Get biller information
     * 
     * @param billerId - 14 character alphanumeric biller ID
     * @return Biller information
     */
    @GetMapping("/biller-info/{billerId}")
    public ResponseEntity<ApiResponse<BillerInfoResponse>> getBillerInfo(
            @PathVariable
            @NotBlank(message = "Biller ID cannot be blank")
            @Size(min = 14, max = 14, message = "Biller ID must be exactly 14 characters")
            String billerId) {
        
        log.info("API Request: GET /biller-info/{}", billerId);
        
        BillerInfoResponse response = billerInfoService.getBillerInfo(billerId);
        
        return ResponseEntity.ok(ApiResponse.success(
                "Biller information retrieved successfully",
                response
        ));
    }
    
    /**
     * Test endpoint with hardcoded test biller ID
     */
    @GetMapping("/test/biller-info")
    public ResponseEntity<ApiResponse<BillerInfoResponse>> testBillerInfo() {
        
        String testBillerId = "OTME00005XXZ43";
        log.info("Test API Request: GET /test/biller-info with billerId: {}", testBillerId);
        
        BillerInfoResponse response = billerInfoService.getBillerInfo(testBillerId);
        
        return ResponseEntity.ok(ApiResponse.success(
                "Test successful - Biller information retrieved",
                response
        ));
    }
    
    /**
     * Delete all biller info from database
     */
    @DeleteMapping("/biller-info/delete-all")
    public ResponseEntity<ApiResponse<String>> deleteAllBillerInfo() {
        log.info("API Request: DELETE /biller-info/delete-all");
        
        billerInfoService.deleteAllBillerInfo();
        
        return ResponseEntity.ok(ApiResponse.success(
                "All biller information deleted successfully"
        ));
    }
    
    /**
     * Delete a specific biller by ID
     */
    @DeleteMapping("/biller-info/{billerId}")
    public ResponseEntity<ApiResponse<String>> deleteBillerById(
            @PathVariable
            @NotBlank(message = "Biller ID cannot be blank")
            @Size(min = 14, max = 14, message = "Biller ID must be exactly 14 characters")
            String billerId) {
        log.info("API Request: DELETE /biller-info/{}", billerId);
        
        billerInfoService.deleteBillerById(billerId);
        
        return ResponseEntity.ok(ApiResponse.success(
                "Biller deleted successfully"
        ));
    }
    
    /**
     * Add a biller by fetching its info from BillAvenue
     */
    @PostMapping("/biller-info/add")
    public ResponseEntity<ApiResponse<BillerSummary>> addBillerInfo(
            @RequestBody @Validated AddBillerRequest request) {
        log.info("API Request: POST /biller-info/add for billerId: {}", request.getBillerId());
        
        BillerSummary summary = billerInfoService.addBillerInfo(request.getBillerId());
        
        return ResponseEntity.ok(ApiResponse.success(
                "Biller added successfully",
                summary
        ));
    }
    
    /**
     * Get all biller IDs and names
     */
    @GetMapping("/biller-info/all")
    public ResponseEntity<ApiResponse<List<BillerSummary>>> getAllBillers() {
        log.info("API Request: GET /biller-info/all");
        
        List<BillerSummary> billers = billerInfoService.getAllBillers();
        
        return ResponseEntity.ok(ApiResponse.success(
                "Billers retrieved successfully",
                billers
        ));
    }
    
    @Data
    public static class AddBillerRequest {
        @NotBlank(message = "Biller ID cannot be blank")
        @Size(min = 14, max = 14, message = "Biller ID must be exactly 14 characters")
        private String billerId;
    }
}
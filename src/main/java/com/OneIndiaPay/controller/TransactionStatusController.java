package com.OneIndiaPay.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.OneIndiaPay.Service.TransactionStatusService;
import com.OneIndiaPay.dto.ApiResponse;
import com.OneIndiaPay.dto.TransactionStatusRequest;
import com.OneIndiaPay.dto.TransactionStatusResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/billavenue")
@RequiredArgsConstructor
public class TransactionStatusController {
    
    private final TransactionStatusService transactionStatusService;
    
    @PostMapping("/transaction-status")
    public ResponseEntity<ApiResponse<TransactionStatusResponse>> getTransactionStatus(@RequestBody TransactionStatusRequest request) {
        log.info("API Request: POST /transaction-status for trackType: {}", request.getTrackType());
        
        TransactionStatusResponse response = transactionStatusService.getTransactionStatus(request);
        
        return ResponseEntity.ok(ApiResponse.success("Transaction status retrieved successfully", response));
    }
    
    @GetMapping("/transaction-status/{trackType}/{trackValue}")
    public ResponseEntity<ApiResponse<TransactionStatusResponse>> getTransactionStatusByPath(
            @PathVariable String trackType,
            @PathVariable String trackValue) {
        
        log.info("API Request: GET /transaction-status/{}/{}", trackType, trackValue);
        
        TransactionStatusRequest request = new TransactionStatusRequest();
        request.setTrackType(trackType);
        request.setTrackValue(trackValue);
        
        TransactionStatusResponse response = transactionStatusService.getTransactionStatus(request);
        
        return ResponseEntity.ok(ApiResponse.success("Transaction status retrieved successfully", response));
    }
}

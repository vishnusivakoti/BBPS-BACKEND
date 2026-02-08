package com.OneIndiaPay.controller;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.OneIndiaPay.Service.BillAvenueService;
import com.OneIndiaPay.dto.BillPaymentRequest;
import com.OneIndiaPay.dto.BillPaymentResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/billavenue")
@RequiredArgsConstructor
public class BillAvenueController {
    
    private final BillAvenueService billAvenueService;
    
    @GetMapping("/biller-info/{billerId}")
    public ResponseEntity<String> getBillerInfo(@PathVariable String billerId) {
        String response = billAvenueService.getBillerInfo(billerId);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/bill-payment")
    public ResponseEntity<BillPaymentResponse> processBillPayment(
            @RequestBody BillPaymentRequest request) {
        BillPaymentResponse response = billAvenueService.processBillPayment(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/transaction-status/{txnRefId}")
    public ResponseEntity<String> checkTransactionStatus(@PathVariable String txnRefId) {
        String response = billAvenueService.checkTransactionStatus(txnRefId);
        return ResponseEntity.ok(response);
    }
}
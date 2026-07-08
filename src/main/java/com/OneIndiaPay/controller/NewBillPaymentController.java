package com.OneIndiaPay.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.OneIndiaPay.Service.NewBillPaymentService;
import com.OneIndiaPay.dto.ApiResponse;
import com.OneIndiaPay.dto.BillPaymentRequest;
import com.OneIndiaPay.dto.BillPaymentResponse;
import com.OneIndiaPay.dto.GeneratePaymentRequest;
import com.OneIndiaPay.dto.TransactionDTO;
import com.OneIndiaPay.entity.User;
import com.OneIndiaPay.repository.BillPaymentRepository;
import com.OneIndiaPay.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/api/v2/billavenue")
@RequiredArgsConstructor
public class NewBillPaymentController {
    
    private final NewBillPaymentService billPaymentService;
    private final BillPaymentRepository billPaymentRepository;
    private final UserRepository userRepository;
    
    @PostMapping("/bill-payment")
    public ResponseEntity<ApiResponse<BillPaymentResponse>> makePayment(@RequestBody BillPaymentRequest request) {
        log.info("API Request: POST /bill-payment for billerId: {}", request.getBillerId());
        
        BillPaymentResponse response = billPaymentService.makePayment(request);
        
        return ResponseEntity.ok(ApiResponse.success("Payment processed successfully", response));
    }
    
    @PostMapping("/generate-payment-request")
    public ResponseEntity<ApiResponse<BillPaymentRequest>> generatePaymentRequest(@RequestBody GeneratePaymentRequest request) {
        log.info("API Request: POST /generate-payment-request for billerId: {}", request.getBillFetchResponse().getBillerId());
        
        BillPaymentRequest paymentRequest = billPaymentService.generatePaymentRequest(request);
        
        return ResponseEntity.ok(ApiResponse.success("Payment request generated successfully", paymentRequest));
    }
    
    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<List<TransactionDTO>>> getUserTransactions() {
        log.info("API Request: GET /transactions");
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body(ApiResponse.error("User not authenticated"));
        }
        
        String email = authentication.getName();
        Optional<User> userOpt = userRepository.findByEmail(email);
        
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(ApiResponse.error("User not found"));
        }
        
        List<TransactionDTO> transactions = billPaymentRepository.findByUserId(userOpt.get().getId())
            .stream()
            .map(payment -> {
                String consumerNumber = payment.getInputParams() != null && !payment.getInputParams().isEmpty()
                    ? payment.getInputParams().get(0).getParamValue()
                    : "N/A";
                
                return new TransactionDTO(
                    payment.getId(),
                    payment.getCreatedAt(),
                    payment.getBillerName(),
                    consumerNumber,
                    payment.getTxnRefId(),
                    payment.getRequestId(),
                    payment.getRespAmount(),
                    payment.getPaymentMode(),
                    payment.getResponseCode(),
                    payment.getResponseReason()
                );
            })
            .toList();
        
        return ResponseEntity.ok(ApiResponse.success("Transactions fetched successfully", transactions));
    }
}

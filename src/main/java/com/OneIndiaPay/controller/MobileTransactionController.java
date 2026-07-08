package com.OneIndiaPay.controller;

import com.OneIndiaPay.Service.OtpService;
import com.OneIndiaPay.entity.BillPayment;
import com.OneIndiaPay.repository.BillPaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/mobile")
@RequiredArgsConstructor
public class MobileTransactionController {
    
    private final BillPaymentRepository billPaymentRepository;
    private final OtpService otpService;
    
    @GetMapping("/transactions/{mobileNumber}")
    public ResponseEntity<List<BillPayment>> getTransactionsByMobile(@PathVariable String mobileNumber) {
        try {
            List<BillPayment> transactions = billPaymentRepository.findByCustomerMobileOrderByCreatedAtDesc(mobileNumber);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            log.error("Failed to fetch transactions for mobile: {}", mobileNumber, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @PostMapping("/send-otp")
    public ResponseEntity<Map<String, Object>> sendOtp(@RequestBody Map<String, String> request) {
        try {
            String mobileNumber = request.get("mobileNumber");
            if (mobileNumber == null || mobileNumber.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Mobile number is required"));
            }
            
            // Validate mobile number format
            String cleanMobile = mobileNumber.replaceAll("[^0-9]", "");
            if (cleanMobile.length() != 10) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Please enter a valid 10-digit mobile number"));
            }
            
            log.info("Sending OTP to mobile number: {}", mobileNumber);
            boolean sent = otpService.sendOtp(mobileNumber);
            if (sent) {
                return ResponseEntity.ok(Map.of("success", true, "message", "OTP sent successfully"));
            } else {
                return ResponseEntity.internalServerError().body(Map.of("success", false, "message", "Failed to send OTP. Please try again."));
            }
        } catch (Exception e) {
            log.error("Error sending OTP", e);
            return ResponseEntity.internalServerError().body(Map.of("success", false, "message", "Internal server error: " + e.getMessage()));
        }
    }
    
    @PostMapping("/verify-otp")
    public ResponseEntity<Map<String, Object>> verifyOtp(@RequestBody Map<String, String> request) {
        try {
            String mobileNumber = request.get("mobileNumber");
            String otp = request.get("otp");
            
            if (mobileNumber == null || otp == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Mobile number and OTP are required"));
            }
            
            boolean verified = otpService.verifyOtp(mobileNumber, otp);
            if (verified) {
                return ResponseEntity.ok(Map.of("success", true, "message", "OTP verified successfully"));
            } else {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Invalid OTP"));
            }
        } catch (Exception e) {
            log.error("Error verifying OTP", e);
            return ResponseEntity.internalServerError().body(Map.of("success", false, "message", "Internal server error"));
        }
    }
}
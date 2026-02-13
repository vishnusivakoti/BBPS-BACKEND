package com.OneIndiaPay.controller;

import com.OneIndiaPay.dto.ApiResponse;
import com.OneIndiaPay.entity.Transaction;
import com.OneIndiaPay.entity.User;
import com.OneIndiaPay.repository.TransactionRepository;
import com.OneIndiaPay.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {
    
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<Transaction>>> getTransactionHistory() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            List<Transaction> transactions = transactionRepository.findByUserIdOrderByTransactionDateDesc(user.getId());
            
            return ResponseEntity.ok(ApiResponse.success("Transaction history retrieved", transactions));
        } catch (Exception e) {
            log.error("Error fetching transaction history", e);
            return ResponseEntity.ok(ApiResponse.success("Transaction history retrieved", List.of()));
        }
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<Transaction>>> getTransactionsByCategory(@PathVariable String category) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Map category to biller ID patterns
        String pattern = getCategoryPattern(category);
        List<Transaction> transactions = transactionRepository.findByUserIdAndBillerIdContainingOrderByTransactionDateDesc(user.getId(), pattern);
        
        return ResponseEntity.ok(ApiResponse.success("Transactions retrieved for " + category, transactions));
    }
    
    @GetMapping("/search/txn-ref/{txnRefId}")
    public ResponseEntity<ApiResponse<List<Transaction>>> searchByTxnRefId(@PathVariable String txnRefId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Transaction> transactions = transactionRepository.findByUserIdAndTransactionRefIdContainingOrderByTransactionDateDesc(user.getId(), txnRefId);
        
        return ResponseEntity.ok(ApiResponse.success("Transactions found", transactions));
    }
    
    @GetMapping("/search/request-id/{requestId}")
    public ResponseEntity<ApiResponse<List<Transaction>>> searchByRequestId(@PathVariable String requestId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Transaction> transactions = transactionRepository.findByUserIdAndRequestIdContainingOrderByTransactionDateDesc(user.getId(), requestId);
        
        return ResponseEntity.ok(ApiResponse.success("Transactions found", transactions));
    }
    
    private String getCategoryPattern(String category) {
        return switch (category.toLowerCase()) {
            case "electricity" -> "ELECT";
            case "broadband" -> "DIG08";
            case "dth" -> "DIG05";
            case "mobile prepaid" -> "OTME";
            case "mobile postpaid" -> "DIG06";
            case "fastag" -> "FASTAG";
            case "lpg gas" -> "GAS";
            case "insurance" -> "GI";
            case "loan" -> "LOAN";
            default -> "";
        };
    }
}

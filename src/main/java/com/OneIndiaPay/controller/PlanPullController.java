package com.OneIndiaPay.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.OneIndiaPay.Service.PlanPullService;
import com.OneIndiaPay.dto.ApiResponse;
import com.OneIndiaPay.dto.PlanPullRequest;
import com.OneIndiaPay.dto.PlanPullResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;

@Slf4j
@RestController
@RequestMapping("/api/v1/billavenue")
@RequiredArgsConstructor
public class PlanPullController {
    
    private final PlanPullService planPullService;
    
    @PostMapping("/plan-pull")
    public ResponseEntity<ApiResponse<PlanPullResponse>> getPlanDetails(@RequestBody PlanPullRequest request) {
        log.info("API Request: POST /plan-pull for {} biller(s)", request.getBillerId().size());
        
        PlanPullResponse response = planPullService.getPlanDetails(request);
        
        return ResponseEntity.ok(ApiResponse.success("Plan details retrieved successfully", response));
    }
    
    @GetMapping("/plan-pull/{billerId}")
    public ResponseEntity<ApiResponse<PlanPullResponse>> getPlanDetailsByPath(@PathVariable String billerId) {
        log.info("API Request: GET /plan-pull/{}", billerId);
        
        PlanPullRequest request = new PlanPullRequest();
        request.setBillerId(Arrays.asList(billerId));
        
        PlanPullResponse response = planPullService.getPlanDetails(request);
        
        return ResponseEntity.ok(ApiResponse.success("Plan details retrieved successfully", response));
    }
}

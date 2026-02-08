package com.OneIndiaPay.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.OneIndiaPay.Service.BillFetchService;
import com.OneIndiaPay.dto.ApiResponse;
import com.OneIndiaPay.dto.BillFetchRequest;
import com.OneIndiaPay.dto.BillFetchResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/billavenue")
@RequiredArgsConstructor
public class BillFetchController {
    
    private final BillFetchService billFetchService;
    
    @PostMapping("/bill-fetch")
    public ResponseEntity<ApiResponse<BillFetchResponse>> fetchBill(@RequestBody BillFetchRequest request) {
        log.info("API Request: POST /bill-fetch for billerId: {}", request.getBillerId());
        
        BillFetchResponse response = billFetchService.fetchBill(request);
        
        return ResponseEntity.ok(ApiResponse.success("Bill fetched successfully", response));
    }
    
    @GetMapping("/test/bill-fetch/{billerId}/{customerId}")
    public ResponseEntity<ApiResponse<BillFetchResponse>> testBillFetch(
            @PathVariable String billerId,
            @PathVariable String customerId) {
        log.info("Test API Request: GET /test/bill-fetch/{}/{}", billerId, customerId);
        
        BillFetchRequest request = new BillFetchRequest();
        request.setAgentId("CC01CC01513515340681");
        request.setBillerId(billerId);
        
        BillFetchRequest.AgentDeviceInfo deviceInfo = new BillFetchRequest.AgentDeviceInfo();
        deviceInfo.setInitChannel("AGT");
        deviceInfo.setIp("192.168.2.183");
        deviceInfo.setMac("01-23-45-67-89-ab");
        request.setAgentDeviceInfo(deviceInfo);
        
        BillFetchRequest.CustomerInfo customerInfo = new BillFetchRequest.CustomerInfo();
        customerInfo.setCustomerMobile("9892506507");
        customerInfo.setCustomerEmail("kishor.anand@avenues.info");
        customerInfo.setCustomerAdhaar("548550008000");
        customerInfo.setCustomerPan("AAAPZ1234C");
        request.setCustomerInfo(customerInfo);
        
        BillFetchRequest.InputParams inputParams = new BillFetchRequest.InputParams();
        List<BillFetchRequest.Input> inputs = new ArrayList<>();
        BillFetchRequest.Input input = new BillFetchRequest.Input();
        input.setParamName("CustomerId");
        input.setParamValue(customerId);
        inputs.add(input);
        inputParams.setInput(inputs);
        request.setInputParams(inputParams);
        
        BillFetchResponse response = billFetchService.fetchBill(request);
        
        return ResponseEntity.ok(ApiResponse.success("Test successful - Bill fetched", response));
    }
}

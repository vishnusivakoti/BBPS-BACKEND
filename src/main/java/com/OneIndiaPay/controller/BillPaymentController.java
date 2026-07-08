// package com.OneIndiaPay.controller;

// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.*;

// import com.OneIndiaPay.Service.BillPaymentService;
// import com.OneIndiaPay.Service.CCF1CalculationService;
// import com.OneIndiaPay.Service.PrepaidRechargeJsonService;
// import com.OneIndiaPay.Service.SimplePrepaidRechargeService;
// import com.OneIndiaPay.dto.*;

// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;

// import java.util.ArrayList;
// import java.util.List;

// @Slf4j
// @RestController
// @RequestMapping("/api/v1/billavenue")
// @RequiredArgsConstructor
// public class BillPaymentController {
    
//     private final BillPaymentService billPaymentService;
//     private final CCF1CalculationService ccf1CalculationService;
//     private final PrepaidRechargeJsonService prepaidRechargeJsonService;
//     private final SimplePrepaidRechargeService simplePrepaidRechargeService;
    
//     @PostMapping("/simple-prepaid-recharge")
//     public ResponseEntity<ApiResponse<BillPaymentResponse>> simplePrepaidRecharge(@RequestBody SimplePrepaidRequest request) {
//         log.info("API Request: POST /simple-prepaid-recharge for mobile: {}", request.getMobileNumber());
        
//         BillPaymentResponse response = simplePrepaidRechargeService.recharge(request);
        
//         return ResponseEntity.ok(ApiResponse.success("Simple prepaid recharge processed", response));
//     }
    
//     @PostMapping("/prepaid-recharge")
//     public ResponseEntity<ApiResponse<BillPaymentResponse>> prepaidRecharge(@RequestBody PrepaidRechargeRequest request) {
//         log.info("API Request: POST /prepaid-recharge for mobile: {}", request.getMobileNumber());
        
//         BillPaymentResponse response = prepaidRechargeJsonService.recharge(request);
        
//         return ResponseEntity.ok(ApiResponse.success("Prepaid recharge processed successfully", response));
//     }
    
//     @PostMapping("/bill-payment")
//     public ResponseEntity<ApiResponse<BillPaymentResponse>> payBill(@RequestBody BillPaymentRequest request) {
//         log.info("API Request: POST /bill-payment for billerId: {}", request.getBillerId());
        
//         // Auto-calculate CCF1 if not provided and amount is present
//         if (request.getAmountInfo() != null && request.getAmountInfo().getAmount() != null) {
//             long amount = Long.parseLong(request.getAmountInfo().getAmount());
            
//             // Calculate CCF1 for NCMC Recharge (STAT billers) and Prepaid Meter (PREP billers)
//             if (request.getBillerId() != null && 
//                 (request.getBillerId().startsWith("STAT") || request.getBillerId().contains("PREP"))) {
//                 long ccf1 = ccf1CalculationService.calculateCCF1("NCMC Recharge", amount);
//                 request.getAmountInfo().setCCF1(String.valueOf(ccf1));
//                 log.info("Auto-calculated CCF1: {} paise for amount: {} paise", ccf1, amount);
//             }
//         }
        
//         BillPaymentResponse response = billPaymentService.payBill(request);
        
//         return ResponseEntity.ok(ApiResponse.success("Bill payment processed successfully", response));
//     }
    
//     @PostMapping("/generate-payment-request")
//     public ResponseEntity<ApiResponse<BillPaymentRequest>> generatePaymentRequest(@RequestBody GeneratePaymentRequest request) {
//         log.info("API Request: POST /generate-payment-request for billerId: {}", request.getFetchRequest().getBillerId());
        
//         BillPaymentRequest paymentRequest = new BillPaymentRequest();
//         BillFetchRequest fetchReq = request.getFetchRequest();
//         BillFetchResponse fetchResp = request.getFetchResponse();
        
//         paymentRequest.setAgentId(fetchReq.getAgentId());
//         paymentRequest.setBillerId(fetchReq.getBillerId());
//         paymentRequest.setBillerAdhoc(request.getBillerAdhoc() != null ? request.getBillerAdhoc() : "false");
        
//         // Agent Device Info
//         BillPaymentRequest.AgentDeviceInfo deviceInfo = new BillPaymentRequest.AgentDeviceInfo();
//         deviceInfo.setInitChannel(fetchReq.getAgentDeviceInfo().getInitChannel());
//         deviceInfo.setIp(fetchReq.getAgentDeviceInfo().getIp());
//         deviceInfo.setMac(fetchReq.getAgentDeviceInfo().getMac());
//         deviceInfo.setApp(fetchReq.getAgentDeviceInfo().getApp());
//         deviceInfo.setImei(fetchReq.getAgentDeviceInfo().getImei());
//         deviceInfo.setOs(fetchReq.getAgentDeviceInfo().getOs());
//         paymentRequest.setAgentDeviceInfo(deviceInfo);
        
//         // Customer Info with remitter name for amounts > 50000
//         BillPaymentRequest.CustomerInfo customerInfo = new BillPaymentRequest.CustomerInfo();
//         customerInfo.setCustomerMobile(fetchReq.getCustomerInfo().getCustomerMobile());
//         customerInfo.setCustomerEmail(fetchReq.getCustomerInfo().getCustomerEmail());
//         customerInfo.setCustomerAdhaar(fetchReq.getCustomerInfo().getCustomerAdhaar());
//         customerInfo.setCustomerPan(fetchReq.getCustomerInfo().getCustomerPan());
        
//         long amount = Long.parseLong(fetchResp.getBillerResponse().getBillAmount());
//         if (amount > 5000000) {
//             customerInfo.setREMITTER_NAME(fetchResp.getBillerResponse().getCustomerName());
//         }
//         paymentRequest.setCustomerInfo(customerInfo);
        
//         // Input Params
//         BillPaymentRequest.InputParams inputParams = new BillPaymentRequest.InputParams();
//         List<BillPaymentRequest.Input> inputs = new ArrayList<>();
//         for (BillFetchResponse.Input input : fetchResp.getInputParams().getInput()) {
//             BillPaymentRequest.Input payInput = new BillPaymentRequest.Input();
//             payInput.setParamName(input.getParamName());
//             payInput.setParamValue(input.getParamValue());
//             inputs.add(payInput);
//         }
//         inputParams.setInput(inputs);
//         paymentRequest.setInputParams(inputParams);
        
//         // Biller Response
//         BillPaymentRequest.BillerResponse billerResponse = new BillPaymentRequest.BillerResponse();
//         billerResponse.setBillAmount(fetchResp.getBillerResponse().getBillAmount());
//         billerResponse.setBillDate(fetchResp.getBillerResponse().getBillDate());
//         billerResponse.setBillNumber(fetchResp.getBillerResponse().getBillNumber());
//         billerResponse.setBillPeriod(fetchResp.getBillerResponse().getBillPeriod());
//         billerResponse.setCustomerName(fetchResp.getBillerResponse().getCustomerName());
//         billerResponse.setDueDate(fetchResp.getBillerResponse().getDueDate());
        
//         // Include amountOptions if present
//         if (fetchResp.getBillerResponse().getAmountOptions() != null) {
//             BillPaymentRequest.AmountOptions amountOptions = new BillPaymentRequest.AmountOptions();
//             List<BillPaymentRequest.Option> options = new ArrayList<>();
//             for (BillFetchResponse.Option fetchOption : fetchResp.getBillerResponse().getAmountOptions().getOption()) {
//                 BillPaymentRequest.Option option = new BillPaymentRequest.Option();
//                 option.setAmountName(fetchOption.getAmountName());
//                 option.setAmountValue(fetchOption.getAmountValue());
//                 options.add(option);
//             }
//             amountOptions.setOption(options);
//             billerResponse.setAmountOptions(amountOptions);
//         }
        
//         paymentRequest.setBillerResponse(billerResponse);
        
//         // Additional Info
//         if (fetchResp.getAdditionalInfo() != null && fetchResp.getAdditionalInfo().getInfo() != null) {
//             BillPaymentRequest.AdditionalInfo additionalInfo = new BillPaymentRequest.AdditionalInfo();
//             List<BillPaymentRequest.Info> infos = new ArrayList<>();
//             for (BillFetchResponse.Info info : fetchResp.getAdditionalInfo().getInfo()) {
//                 BillPaymentRequest.Info payInfo = new BillPaymentRequest.Info();
//                 payInfo.setInfoName(info.getInfoName());
//                 payInfo.setInfoValue(info.getInfoValue());
//                 infos.add(payInfo);
//             }
//             additionalInfo.setInfo(infos);
//             paymentRequest.setAdditionalInfo(additionalInfo);
//         }
        
//         // Payment Ref ID from fetch response
//         paymentRequest.setPaymentRefId(fetchResp.getRequestId());
        
//         // Amount Info
//         BillPaymentRequest.AmountInfo amountInfo = new BillPaymentRequest.AmountInfo();
//         amountInfo.setAmount(fetchResp.getBillerResponse().getBillAmount());
//         amountInfo.setCurrency("356");
//         amountInfo.setCustConvFee("0");
//         paymentRequest.setAmountInfo(amountInfo);
        
//         // Payment Method
//         BillPaymentRequest.PaymentMethod paymentMethod = new BillPaymentRequest.PaymentMethod();
//         paymentMethod.setPaymentMode(request.getPaymentMode() != null ? request.getPaymentMode() : "Cash");
//         paymentMethod.setQuickPay("N");
//         paymentMethod.setSplitPay("N");
//         paymentRequest.setPaymentMethod(paymentMethod);
        
//         // Payment Info
//         BillPaymentRequest.PaymentInfo paymentInfo = new BillPaymentRequest.PaymentInfo();
//         List<BillPaymentRequest.Info> payInfoList = new ArrayList<>();
//         BillPaymentRequest.Info info = new BillPaymentRequest.Info();
//         info.setInfoName("Payment Account Info");
//         info.setInfoValue("cash");
//         payInfoList.add(info);
//         paymentInfo.setInfo(payInfoList);
//         paymentRequest.setPaymentInfo(paymentInfo);
        
//         return ResponseEntity.ok(ApiResponse.success("Payment request generated successfully", paymentRequest));
//     }
// }

package com.OneIndiaPay.Service;

import java.io.StringReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.OneIndiaPay.config.BillAvenueConfig;
import com.OneIndiaPay.dto.BillAvenueApiResponse;
import com.OneIndiaPay.dto.BillPaymentRequest;
import com.OneIndiaPay.dto.BillPaymentResponse;
import com.OneIndiaPay.dto.GeneratePaymentRequest;
import com.OneIndiaPay.entity.*;
import com.OneIndiaPay.exception.BillAvenueException;
import com.OneIndiaPay.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class NewBillPaymentService {
    
    private final BillAvenueConfig config;
    private final EncryptionService encryptionService;
    private final RequestIdGenerator requestIdGenerator;
    private final RestTemplate restTemplate;
    private final BillerInfoRepository billerInfoRepository;
    private final BillPaymentRepository billPaymentRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    private final SmsService smsService;
    
    public BillPaymentRequest generatePaymentRequest(GeneratePaymentRequest request) {
        log.info("Generating payment request for billerId: {}", request.getBillFetchResponse().getBillerId());
        
        BillPaymentRequest paymentRequest = new BillPaymentRequest();
        
        // Set from bill fetch request
        paymentRequest.setBillerAdhoc(true);
        paymentRequest.setAgentId(request.getBillFetchRequest().getAgentId());
        
        // Set device info from bill fetch request
        BillPaymentRequest.AgentDeviceInfo deviceInfo = new BillPaymentRequest.AgentDeviceInfo();
        deviceInfo.setIp(request.getBillFetchRequest().getAgentDeviceInfo().getIp());
        deviceInfo.setInitChannel(request.getBillFetchRequest().getAgentDeviceInfo().getInitChannel());
        deviceInfo.setMac(request.getBillFetchRequest().getAgentDeviceInfo().getMac());
        paymentRequest.setAgentDeviceInfo(deviceInfo);
        
        // Set customer info from bill fetch request
        BillPaymentRequest.CustomerInfo customerInfo = new BillPaymentRequest.CustomerInfo();
        customerInfo.setCustomerMobile(request.getBillFetchRequest().getCustomerInfo().getCustomerMobile());
        customerInfo.setREMITTER_NAME(request.getBillFetchRequest().getCustomerInfo().getREMITTER_NAME());
        customerInfo.setCustomerEmail(request.getBillFetchRequest().getCustomerInfo().getCustomerEmail());
        customerInfo.setCustomerAdhaar(request.getBillFetchRequest().getCustomerInfo().getCustomerAdhaar());
        customerInfo.setCustomerPan(request.getBillFetchRequest().getCustomerInfo().getCustomerPan());
        paymentRequest.setCustomerInfo(customerInfo);
        
        // Set biller info - use billerId from request if not in response
        String billerId = request.getBillFetchResponse().getBillerId();
        if (billerId == null || billerId.isEmpty()) {
            billerId = request.getBillFetchRequest().getBillerId();
        }
        paymentRequest.setBillerId(billerId);
        
        // Set input params
        BillPaymentRequest.InputParams inputParams = new BillPaymentRequest.InputParams();
        List<BillPaymentRequest.Input> inputs = new ArrayList<>();
        for (GeneratePaymentRequest.InputParam param : request.getBillFetchResponse().getInputParams().getInput()) {
            BillPaymentRequest.Input input = new BillPaymentRequest.Input();
            input.setParamName(param.getParamName());
            input.setParamValue(param.getParamValue());
            inputs.add(input);
        }
        inputParams.setInput(inputs);
        paymentRequest.setInputParams(inputParams);
        
        // Set biller response
        BillPaymentRequest.BillerResponse billerResponse = new BillPaymentRequest.BillerResponse();
        billerResponse.setBillAmount(request.getBillFetchResponse().getBillerResponse().getBillAmount());
        billerResponse.setBillNumber(request.getBillFetchResponse().getBillerResponse().getBillNumber());
        billerResponse.setCustomerName(request.getBillFetchResponse().getBillerResponse().getCustomerName());
        billerResponse.setBillDate(request.getBillFetchResponse().getBillerResponse().getBillDate());
        billerResponse.setDueDate(request.getBillFetchResponse().getBillerResponse().getDueDate());
        billerResponse.setBillPeriod(request.getBillFetchResponse().getBillerResponse().getBillPeriod());
        
        // Set amountOptions if present
        if (request.getBillFetchResponse().getBillerResponse().getAmountOptions() != null) {
            BillPaymentRequest.AmountOptions amountOptions = new BillPaymentRequest.AmountOptions();
            List<BillPaymentRequest.Option> options = new ArrayList<>();
            for (GeneratePaymentRequest.Option option : request.getBillFetchResponse().getBillerResponse().getAmountOptions().getOption()) {
                BillPaymentRequest.Option opt = new BillPaymentRequest.Option();
                opt.setAmountName(option.getAmountName());
                opt.setAmountValue(option.getAmountValue());
                options.add(opt);
            }
            amountOptions.setOption(options);
            billerResponse.setAmountOptions(amountOptions);
        }
        
        paymentRequest.setBillerResponse(billerResponse);
        
        // Set additional info
        if (request.getBillFetchResponse().getAdditionalInfo() != null) {
            BillPaymentRequest.AdditionalInfo additionalInfo = new BillPaymentRequest.AdditionalInfo();
            List<BillPaymentRequest.Info> infos = new ArrayList<>();
            for (GeneratePaymentRequest.Info info : request.getBillFetchResponse().getAdditionalInfo().getInfo()) {
                BillPaymentRequest.Info infoItem = new BillPaymentRequest.Info();
                infoItem.setInfoName(info.getInfoName());
                infoItem.setInfoValue(info.getInfoValue());
                infos.add(infoItem);
            }
            additionalInfo.setInfo(infos);
            paymentRequest.setAdditionalInfo(additionalInfo);
        }
        
        // Generate payment ref ID - use requestId from bill fetch if provided
        String paymentRefId = (request.getBillFetchResponse().getRequestId() != null && 
                              !request.getBillFetchResponse().getRequestId().isEmpty()) 
                ? request.getBillFetchResponse().getRequestId() 
                : requestIdGenerator.generate();
        paymentRequest.setPaymentRefId(paymentRefId);
        
        // Determine payment amount based on selected option
        String paymentAmount = request.getBillFetchResponse().getBillerResponse().getBillAmount();
        List<BillPaymentRequest.AmountTag> amountTags = new ArrayList<>();
        
        if (request.getBillFetchResponse().getBillerResponse().getAmountOptions() != null &&
            !request.getBillFetchResponse().getBillerResponse().getAmountOptions().getOption().isEmpty()) {
            
            String targetOptionName = null;
            
            if (request.getSelectedAmountOption() != null) {
                targetOptionName = request.getSelectedAmountOption();
            } else {
                if ("MAHA00000LAT01".equals(billerId)) {
                    targetOptionName = "Late Payment Amount";
                } else if ("MAHA00000TES01".equals(billerId)) {
                    targetOptionName = "Early Payment Amount";
                } else {
                    targetOptionName = request.getBillFetchResponse().getBillerResponse()
                        .getAmountOptions().getOption().get(0).getAmountName();
                }
            }
            
            for (GeneratePaymentRequest.Option option : request.getBillFetchResponse().getBillerResponse().getAmountOptions().getOption()) {
                if (option.getAmountName().equals(targetOptionName)) {
                    paymentAmount = option.getAmountValue();
                    BillPaymentRequest.AmountTag tag = new BillPaymentRequest.AmountTag();
                    tag.setTagName(option.getAmountName());
                    tag.setTagValue(option.getAmountValue());
                    amountTags.add(tag);
                    break;
                }
            }
        }
        
        // Set amount info
        BillPaymentRequest.AmountInfo amountInfo = new BillPaymentRequest.AmountInfo();
        amountInfo.setAmount(Long.parseLong(paymentAmount));
        amountInfo.setCurrency(356);
        amountInfo.setCustConvFee(0);
        if (!amountTags.isEmpty()) {
            amountInfo.setAmountTags(amountTags);
        }
        paymentRequest.setAmountInfo(amountInfo);
        
        // Set payment method
        BillPaymentRequest.PaymentMethod paymentMethod = new BillPaymentRequest.PaymentMethod();
        paymentMethod.setPaymentMode(request.getPaymentMode() != null ? request.getPaymentMode() : "Cash");
        paymentMethod.setQuickPay("N");
        paymentMethod.setSplitPay("N");
        paymentRequest.setPaymentMethod(paymentMethod);
        
        // Set payment info
        BillPaymentRequest.PaymentInfo paymentInfo = new BillPaymentRequest.PaymentInfo();
        List<BillPaymentRequest.Info> paymentInfoList = new ArrayList<>();
        BillPaymentRequest.Info remarksInfo = new BillPaymentRequest.Info();
        remarksInfo.setInfoName("Remarks");
        remarksInfo.setInfoValue("Received");
        paymentInfoList.add(remarksInfo);
        paymentInfo.setInfo(paymentInfoList);
        paymentRequest.setPaymentInfo(paymentInfo);
        
        log.info("Payment request generated successfully with paymentRefId: {}, amount: {}", paymentRefId, paymentAmount);
        return paymentRequest;
    }
    
    public BillPaymentResponse makePayment(BillPaymentRequest request) {
        
        log.info("=== Starting Bill Payment for Biller ID: {} ===", request.getBillerId());
        
        // Set default values
        if (request.getAgentId() == null || request.getAgentId().isEmpty()) {
            request.setAgentId("CC01CC01513515340681");
        }
        
        // Fetch billerAdhoc from database
        Optional<BillerInfo> billerInfoOpt = billerInfoRepository.findById(request.getBillerId());
        if (billerInfoOpt.isPresent()) {
            String adhocValue = billerInfoOpt.get().getBillerAdhoc();
            request.setBillerAdhoc("true".equalsIgnoreCase(adhocValue));
        } else {
            request.setBillerAdhoc(false);
        }
        
        // Set device info defaults
        if (request.getAgentDeviceInfo() == null) {
            request.setAgentDeviceInfo(new BillPaymentRequest.AgentDeviceInfo());
        }
        if (request.getAgentDeviceInfo().getInitChannel() == null) {
            request.getAgentDeviceInfo().setInitChannel("AGT");
        }
        if (request.getAgentDeviceInfo().getIp() == null) {
            request.getAgentDeviceInfo().setIp("192.168.2.183");
        }
        if (request.getAgentDeviceInfo().getMac() == null) {
            request.getAgentDeviceInfo().setMac("01-23-45-67-89-ab");
        }
        
        // Set currency default
        if (request.getAmountInfo() != null && request.getAmountInfo().getCurrency() == null) {
            request.getAmountInfo().setCurrency(356);
        }
        
        // Validate and set remitter info for transactions > ₹50,000
        validateAndSetRemitterInfo(request);
        
        try {
            String xmlRequest = convertToXml(request);
            log.info("XML Request created");
            
            String encryptedRequest = encryptionService.encrypt(
                    xmlRequest,
                    config.getWorkingKey(),
                    config.getIv()
            );
            log.info("Request encrypted successfully");
            
            // IMPORTANT: Use paymentRefId from request (from bill fetch response)
            String requestId = (request.getPaymentRefId() != null && !request.getPaymentRefId().isEmpty()) 
                    ? request.getPaymentRefId() 
                    : requestIdGenerator.generate();
            log.info("Using Request ID: {}", requestId);
            
            String url = config.getBaseUrl() + config.getEndpoints().getBillPayment();
            
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("accessCode", config.getAccessCode());
            formData.add("encRequest", encryptedRequest);
            formData.add("requestId", requestId);
            formData.add("ver", "1.0");
            formData.add("instituteId", config.getInstituteId());
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(formData, headers);
            
            log.info("Sending POST request to BillAvenue...");
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            
            String responseBody = response.getBody();
            if (responseBody == null || responseBody.isEmpty()) {
                throw new BillAvenueException("Empty response received");
            }
            
            String encryptedData;
            if (responseBody.trim().startsWith("<")) {
                BillAvenueApiResponse apiResponse = convertApiResponseFromXml(responseBody);
                if (apiResponse.getSuccess() == null || !apiResponse.getSuccess()) {
                    throw new BillAvenueException("API error: " + apiResponse.getMessage());
                }
                encryptedData = apiResponse.getData();
            } else {
                encryptedData = responseBody.trim();
            }
            
            String decryptedResponse = encryptionService.decrypt(
                    encryptedData.trim(),
                    config.getWorkingKey(),
                    config.getIv()
            );
            
            log.info("Response decrypted successfully");
            log.info("Decrypted XML Response:\n{}", decryptedResponse);
            
            BillPaymentResponse billPaymentResponse = convertFromXml(decryptedResponse);
            billPaymentResponse.setRequestId(requestId);
            log.info("=== Bill Payment completed. Response Code: {} ===", billPaymentResponse.getResponseCode());
            
            // Save payment to database
            savePaymentToDatabase(request, billPaymentResponse, requestId, xmlRequest, decryptedResponse, billerInfoOpt.orElse(null));
            
            // Send SMS for successful payment
            if ("000".equals(billPaymentResponse.getResponseCode()) && request.getCustomerInfo() != null) {
                sendPaymentSuccessSms(request, billPaymentResponse, billerInfoOpt.orElse(null));
            }
            
            return billPaymentResponse;
            
        } catch (Exception e) {
            log.error("Error in makePayment", e);
            throw new BillAvenueException("Failed to process payment: " + e.getMessage());
        }
    }
    
    private void validateAndSetRemitterInfo(BillPaymentRequest request) {
        if (request.getAmountInfo() == null || request.getAmountInfo().getAmount() == null) {
            return;
        }
        
        long amountInPaise = request.getAmountInfo().getAmount();
        long amountInRupees = amountInPaise / 100;
        
        // For transactions > ₹50,000, remitter info is mandatory
        if (amountInRupees > 50000) {
            // Set REMITTER_NAME from billerResponse customerName or user
            if (request.getCustomerInfo() != null) {
                if (request.getCustomerInfo().getREMITTER_NAME() == null || request.getCustomerInfo().getREMITTER_NAME().isEmpty()) {
                    String remitterName = request.getBillerResponse() != null ? 
                        request.getBillerResponse().getCustomerName() : "Customer";
                    request.getCustomerInfo().setREMITTER_NAME(remitterName);
                }
            }
            
            // Set PAYMENT_ACCOUNT_INFO based on payment mode
            if (request.getPaymentInfo() != null && request.getPaymentMethod() != null) {
                if (request.getPaymentInfo().getPAYMENT_ACCOUNT_INFO() == null || 
                    request.getPaymentInfo().getPAYMENT_ACCOUNT_INFO().isEmpty()) {
                    String accountInfo = getPaymentAccountInfo(request);
                    request.getPaymentInfo().setPAYMENT_ACCOUNT_INFO(accountInfo);
                }
            }
        }
    }
    
    private String getPaymentAccountInfo(BillPaymentRequest request) {
        String paymentMode = request.getPaymentMethod().getPaymentMode();
        
        if ("Cash".equalsIgnoreCase(paymentMode)) {
            // For Cash, use PAN if available, otherwise "Cash Payment"
            if (request.getCustomerInfo() != null && 
                request.getCustomerInfo().getCustomerPan() != null && 
                !request.getCustomerInfo().getCustomerPan().isEmpty()) {
                return request.getCustomerInfo().getCustomerPan();
            }
            return "Cash Payment";
        }
        
        // For other payment modes, PAYMENT_ACCOUNT_INFO must be provided in request
        // Format examples:
        // Internet Banking: IFSC|AccountNo or txnReferenceId|txnReferenceId
        // Credit Card: Last4Digits|CardIssuer or TokenizedNo|CardIssuer or txnRefId|txnRefId
        // Debit Card: Last4Digits|CardIssuer or TokenizedNo|CardIssuer or txnRefId|txnRefId
        // UPI: VPA (e.g., 9876543210@upi)
        
        return "Payment";
    }
    
    private String convertToXml(BillPaymentRequest request) {
        try {
            JAXBContext context = JAXBContext.newInstance(BillPaymentRequest.class);
            Marshaller marshaller = context.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, false);
            marshaller.setProperty(Marshaller.JAXB_FRAGMENT, true);
            marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");
            
            StringWriter writer = new StringWriter();
            marshaller.marshal(request, writer);
            return writer.toString();
        } catch (Exception e) {
            log.error("Failed to convert request to XML", e);
            throw new RuntimeException("XML conversion failed", e);
        }
    }
    
    private BillPaymentResponse convertFromXml(String xml) {
        try {
            JAXBContext context = JAXBContext.newInstance(BillPaymentResponse.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            StringReader reader = new StringReader(xml);
            return (BillPaymentResponse) unmarshaller.unmarshal(reader);
        } catch (Exception e) {
            log.error("Failed to parse XML response", e);
            throw new RuntimeException("XML parsing failed: " + e.getMessage(), e);
        }
    }
    
    private BillAvenueApiResponse convertApiResponseFromXml(String xml) {
        try {
            JAXBContext context = JAXBContext.newInstance(BillAvenueApiResponse.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            StringReader reader = new StringReader(xml);
            return (BillAvenueApiResponse) unmarshaller.unmarshal(reader);
        } catch (Exception e) {
            log.error("Failed to parse API response XML", e);
            throw new RuntimeException("API response XML parsing failed: " + e.getMessage(), e);
        }
    }
    
    private void savePaymentToDatabase(BillPaymentRequest request, BillPaymentResponse response, 
                                       String requestId, String rawRequest, String rawResponse, BillerInfo billerInfo) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                log.warn("No authenticated user found, skipping payment save");
                return;
            }
            
            String email = authentication.getName();
            Optional<User> userOpt = userRepository.findByEmail(email);
            if (userOpt.isEmpty()) {
                log.warn("User not found for email: {}", email);
                return;
            }
            
            User user = userOpt.get();
            
            BillPayment billPayment = new BillPayment();
            billPayment.setUser(user);
            billPayment.setBillerId(request.getBillerId());
            billPayment.setBillerName(billerInfo != null ? billerInfo.getBillerName() : null);
            billPayment.setResponseCode(response.getResponseCode());
            billPayment.setResponseReason(response.getResponseReason());
            billPayment.setTxnRefId(response.getTxnRefId());
            billPayment.setApprovalRefNumber(response.getApprovalRefNumber());
            billPayment.setTxnRespType(response.getTxnRespType());
            billPayment.setRequestId(requestId);
            billPayment.setCustConvFee(response.getCustConvFee());
            billPayment.setRespAmount(response.getRespAmount());
            billPayment.setRespBillDate(response.getRespBillDate());
            billPayment.setRespBillNumber(response.getRespBillNumber());
            billPayment.setRespCustomerName(response.getRespCustomerName());
            billPayment.setCustomerMobile(request.getCustomerInfo() != null ? request.getCustomerInfo().getCustomerMobile() : null);
            billPayment.setPaymentMode(request.getPaymentMethod() != null ? request.getPaymentMethod().getPaymentMode() : null);
            billPayment.setRawRequest(rawRequest);
            billPayment.setRawResponse(rawResponse);
            
            // Save input params
            if (request.getInputParams() != null && request.getInputParams().getInput() != null) {
                List<BillPaymentInputParam> inputParams = new ArrayList<>();
                for (BillPaymentRequest.Input input : request.getInputParams().getInput()) {
                    BillPaymentInputParam param = new BillPaymentInputParam();
                    param.setBillPayment(billPayment);
                    param.setParamName(input.getParamName());
                    param.setParamValue(input.getParamValue());
                    inputParams.add(param);
                }
                billPayment.setInputParams(inputParams);
            }
            
            billPaymentRepository.save(billPayment);
            log.info("Payment saved to database for user: {}, txnRefId: {}", user.getEmail(), response.getTxnRefId());
        } catch (Exception e) {
            log.error("Failed to save payment to database", e);
        }
    }
    
    private void sendPaymentSuccessSms(BillPaymentRequest request, BillPaymentResponse response, BillerInfo billerInfo) {
        try {
            String customerMobile = request.getCustomerInfo().getCustomerMobile();
            if (customerMobile == null || customerMobile.isEmpty()) {
                return;
            }
            
            String amount = "₹" + (Long.parseLong(response.getRespAmount()) / 100);
            String billerName = billerInfo != null ? billerInfo.getBillerName() : "Bill";
            String consumerNo = "";
            
            if (request.getInputParams() != null && request.getInputParams().getInput() != null && !request.getInputParams().getInput().isEmpty()) {
                consumerNo = request.getInputParams().getInput().get(0).getParamValue();
            }
            
            String txnRefId = response.getTxnRefId();
            String paymentChannel = request.getPaymentMethod() != null ? request.getPaymentMethod().getPaymentMode() : "Cash";
            
            smsService.sendPaymentSuccessSms(customerMobile, amount, billerName, consumerNo, txnRefId, paymentChannel);
        } catch (Exception e) {
            log.error("Failed to send payment success SMS", e);
        }
    }
}

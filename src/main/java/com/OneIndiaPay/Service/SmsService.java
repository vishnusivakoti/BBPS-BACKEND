package com.OneIndiaPay.Service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class SmsService {
    
    private static final String ACCOUNT_SID = "YOUR_TWILIO_SID";
    private static final String AUTH_TOKEN = "YOUR_TWILIO_TOKEN";
    private static final String FROM_PHONE = "+18382019837"; // Your Twilio phone number
    
    public SmsService() {
        Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
    }
    
    public void sendPaymentSuccessSms(String toPhone, String amount, String billerName, 
                                    String consumerNo, String txnRefId, String paymentChannel) {
        String messageBody = String.format(
            "Thank you for payment of %s against %s, Consumer no%s, B-connect Txn ID %s on %s vide %s.",
            amount, billerName, consumerNo, txnRefId, 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")),
            paymentChannel
        );
        
        sendSms(toPhone, messageBody);
    }
    
    public void sendComplaintRegistrationSms(String toPhone, String txnRefId, String complaintId) {
        String messageBody = String.format(
            "Your Complaint has been registered successfully for B-connect Txn ID %s. Your Complaint ID is %s. You can track status of your complaint using your Complaint ID.",
            txnRefId, complaintId
        );
        
        sendSms(toPhone, messageBody);
    }
    
    private void sendSms(String toPhone, String messageBody) {
        try {
            Message message = Message.creator(
                new PhoneNumber("+91" + toPhone),
                new PhoneNumber(FROM_PHONE),
                messageBody
            ).create();
            
            System.out.println("SMS sent successfully: " + message.getSid());
        } catch (Exception e) {
            System.err.println("Failed to send SMS: " + e.getMessage());
        }
    }
}
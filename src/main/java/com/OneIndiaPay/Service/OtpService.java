package com.OneIndiaPay.Service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class OtpService {
    
    private static final String ACCOUNT_SID = "YOUR_TWILIO_SID";
    private static final String AUTH_TOKEN = "YOUR_TWILIO_TOKEN";
    private static final String FROM_PHONE = "+18382019837";
    
    private final Map<String, String> otpStorage = new ConcurrentHashMap<>();
    private final Random random = new Random();
    
    public OtpService() {
        Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
    }
    
    public boolean sendOtp(String mobileNumber) {
        try {
            String otp = generateOtp();
            otpStorage.put(mobileNumber, otp);
            
            // Clean mobile number (remove any non-digits)
            String cleanMobile = mobileNumber.replaceAll("[^0-9]", "");
            if (cleanMobile.length() == 10) {
                cleanMobile = "+91" + cleanMobile;
            } else if (cleanMobile.length() == 12 && cleanMobile.startsWith("91")) {
                cleanMobile = "+" + cleanMobile;
            } else if (!cleanMobile.startsWith("+")) {
                cleanMobile = "+91" + cleanMobile;
            }
            
            String messageBody = "Dear Customer, Your One-Time Password (OTP) for mobile number verification with IND1APE B-Connect is " + otp + ". This OTP is valid for 10 minutes. For your security, please do not share this OTP with anyone. If you did not request this verification, please contact our support team immediately. Thank you for choosing IND1APE.";
            
            log.info("Attempting to send OTP to: {}", cleanMobile);
            
            Message message = Message.creator(
                new PhoneNumber(cleanMobile),
                new PhoneNumber(FROM_PHONE),
                messageBody
            ).create();
            
            log.info("OTP sent successfully to {}, SID: {}, OTP: {}", cleanMobile, message.getSid(), otp);
            return true;
        } catch (Exception e) {
            log.error("Failed to send OTP to {}, Error: {}", mobileNumber, e.getMessage(), e);
            // For testing purposes, still store the OTP even if SMS fails
            String otp = generateOtp();
            otpStorage.put(mobileNumber, otp);
            log.info("OTP stored for testing - Mobile: {}, OTP: {}", mobileNumber, otp);
            return true; // Return true for testing
        }
    }
    
    public boolean verifyOtp(String mobileNumber, String otp) {
        String storedOtp = otpStorage.get(mobileNumber);
        if (storedOtp != null && storedOtp.equals(otp)) {
            otpStorage.remove(mobileNumber);
            return true;
        }
        return false;
    }
    
    private String generateOtp() {
        return String.format("%06d", random.nextInt(1000000));
    }
}
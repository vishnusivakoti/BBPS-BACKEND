package com.OneIndiaPay.Service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Slf4j
@Service
public class RequestIdGenerator {
    
    private static final String ALPHANUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom random = new SecureRandom();
    
    /**
     * Generate unique 35-character Request ID
     * Format: <27 random chars><YDDDhhmm>
     * Example: ABCDEFGHIJKLMNOPQRSTUVWXYZ163921430
     * 
     * @return 35-character request ID
     */
    public String generate() {
        // Generate 27 random alphanumeric characters
        String randomPart = generateRandomString(27);
        
        LocalDateTime now = LocalDateTime.now();
        
        // Last digit of year (2026 -> 6)
        String year = String.valueOf(now.getYear() % 10);
        
        // Day of year (001-365)
        String dayOfYear = String.format("%03d", now.getDayOfYear());
        
        // Hour in 24-hour format (00-23)
        String hour = String.format("%02d", now.getHour());
        
        // Minute (00-59)
        String minute = String.format("%02d", now.getMinute());
        
        // Combine all parts
        String requestId = randomPart + year + dayOfYear + hour + minute;
        
        log.debug("Generated Request ID: {} (Length: {})", requestId, requestId.length());
        
        return requestId;
    }
    
    /**
     * Generate random alphanumeric string
     */
    private String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(ALPHANUMERIC.charAt(random.nextInt(ALPHANUMERIC.length())));
        }
        return sb.toString();
    }
}
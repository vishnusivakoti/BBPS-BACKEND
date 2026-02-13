package com.OneIndiaPay.Service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CCF1CalculationService {
    
    private static final double GST_RATE = 18.0;
    
    /**
     * Calculate CCF1 fee with GST as per NBBL guidelines
     * Formula: CCF1 = (Payment Amount * percentFee / 100) + flatFee
     * CCF1 + GST = CCF1 + (CCF1 * 18 / 100)
     * 
     * @param paymentAmount Amount in paise
     * @param flatFee Flat fee in paise
     * @param percentFee Percentage fee
     * @return CCF1 fee with GST (floored to nearest integer)
     */
    public String calculateCCF1WithGST(String paymentAmount, String flatFee, String percentFee) {
        try {
            long amount = Long.parseLong(paymentAmount);
            long flat = Long.parseLong(flatFee);
            double percent = Double.parseDouble(percentFee);
            
            // Calculate CCF1
            double ccf1 = (amount * percent / 100) + flat;
            
            // Add GST
            double ccf1WithGST = ccf1 + (ccf1 * GST_RATE / 100);
            
            // Floor to nearest integer
            long finalCCF1 = (long) Math.floor(ccf1WithGST);
            
            log.info("CCF1 Calculation: Amount={}, FlatFee={}, PercentFee={}%, CCF1={}, CCF1+GST={}", 
                     amount, flat, percent, (long)ccf1, finalCCF1);
            
            return String.valueOf(finalCCF1);
            
        } catch (Exception e) {
            log.error("Error calculating CCF1", e);
            return "0";
        }
    }
    
    /**
     * Calculate CCF1 for specific biller category with default fees
     */
    public long calculateCCF1(String billerCategory, long amount) {
        // Default CCF1 parameters (can be fetched from biller MDM)
        long flatFee = 100; // 1 rupee
        double percentFee = 1.2;
        
        String ccf1 = calculateCCF1WithGST(String.valueOf(amount), String.valueOf(flatFee), String.valueOf(percentFee));
        return Long.parseLong(ccf1);
    }
    
    /**
     * Check if biller category requires CCF1
     */
    public boolean requiresCCF1(String billerCategory) {
        if (billerCategory == null) return false;
        
        return billerCategory.equalsIgnoreCase("NCMC Recharge") ||
               billerCategory.equalsIgnoreCase("Prepaid Meter") ||
               billerCategory.equalsIgnoreCase("National Pension System");
    }
}

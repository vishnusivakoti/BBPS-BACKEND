package com.OneIndiaPay.constants;

public class BillValidationErrorCodes {
    
    // NPCI Generated Error Codes (BVR series)
    public static final String BVR001 = "Incorrect / invalid customer account";
    public static final String BVR002 = "Invalid combination of customer parameters";
    public static final String BVR003 = "Recharge amount does not exist for Biller";
    
    // BillAvenue Generated Error Codes (VE series)
    public static final String VE001 = "Agent ID required";
    public static final String VE002 = "Agent ID nomenclature invalid";
    public static final String VE003 = "Agent ID invalid";
    public static final String VE004 = "Biller ID required";
    public static final String VE005 = "Biller ID nomenclature Invalid";
    public static final String VE006 = "Biller ID invalid";
    public static final String VE007 = "Customer input parameter name required";
    public static final String VE008 = "Customer input parameter value required";
    public static final String VE009 = "Customer input parameter min length mismatch";
    public static final String VE010 = "Customer input parameter max length mismatch";
    public static final String VE011 = "Customer input parameter data type mismatch";
    public static final String VE012 = "Customer input parameter mismatch";
    public static final String VE013 = "Duplicate Request ID";
    
    private BillValidationErrorCodes() {
    }
}

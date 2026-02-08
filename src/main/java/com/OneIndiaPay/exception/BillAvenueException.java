package com.OneIndiaPay.exception;

public class BillAvenueException extends RuntimeException {
    
    public BillAvenueException(String message) {
        super(message);
    }
    
    public BillAvenueException(String message, Throwable cause) {
        super(message, cause);
    }
}
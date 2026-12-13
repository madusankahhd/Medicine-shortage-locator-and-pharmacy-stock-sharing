package com.pharmacy.locator.exception;

// Thrown when the pharmacy service or the stock service is not running
public class ServiceUnavailableException extends RuntimeException {

    public ServiceUnavailableException(String message) {
        super(message);
    }
}

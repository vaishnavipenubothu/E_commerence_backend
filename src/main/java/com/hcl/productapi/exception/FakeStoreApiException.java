package com.hcl.productapi.exception;

public class FakeStoreApiException extends RuntimeException {
    public FakeStoreApiException(String message) {
        super(message);
    }

    public FakeStoreApiException(String message, Throwable cause) {
        super(message, cause);
    }
}

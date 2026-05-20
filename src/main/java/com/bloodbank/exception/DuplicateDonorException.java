package com.bloodbank.exception;

public class DuplicateDonorException extends RuntimeException {
    public DuplicateDonorException(String message) {
        super(message);
    }
}

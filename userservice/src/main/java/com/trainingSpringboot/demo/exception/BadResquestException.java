package com.trainingSpringboot.demo.exception;

public class BadResquestException extends RuntimeException {
    public BadResquestException(String message) {
        super(message);
    }
}

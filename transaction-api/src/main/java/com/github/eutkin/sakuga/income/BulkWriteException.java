package com.github.eutkin.sakuga.income;

public class BulkWriteException extends RuntimeException{

    public BulkWriteException(String message) {
        super(message);
    }

    public BulkWriteException(String message, Throwable cause) {
        super(message, cause);
    }
}

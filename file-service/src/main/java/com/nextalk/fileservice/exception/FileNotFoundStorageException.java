package com.nextalk.fileservice.exception;

public class FileNotFoundStorageException extends RuntimeException {
    public FileNotFoundStorageException(String message) {
        super(message);
    }
}

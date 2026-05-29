package com.company.sprintplanner.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " bulunamadı: ID=" + id);
    }

    public ResourceNotFoundException(String message) {
        super(message);
    }
}

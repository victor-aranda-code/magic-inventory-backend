package com.magicinventory.server.exception;

public class RepositoryInventoryException extends RuntimeException {
    public RepositoryInventoryException(String message) {
        super(message);
    }
    
    public RepositoryInventoryException(String message, Throwable cause) {
        super(message, cause);
    }
    
}

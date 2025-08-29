package com.inventory.management.productcatalog.exception;

/**
 * Exception thrown when there's a conflict with existing resources.
 * For example, duplicate names, circular references, etc.
 */
public class ResourceConflictException extends RuntimeException {

    public ResourceConflictException(String message) {
        super(message);
    }

    public ResourceConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
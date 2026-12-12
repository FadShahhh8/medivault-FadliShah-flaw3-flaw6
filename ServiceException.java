package com.medivault.pacs;

/** Internal failure. The message is safe to log but is never sent to the client. */
public class ServiceException extends RuntimeException {
    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
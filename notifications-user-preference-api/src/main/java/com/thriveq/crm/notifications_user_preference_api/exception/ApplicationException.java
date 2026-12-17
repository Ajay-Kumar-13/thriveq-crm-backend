package com.thriveq.crm.notifications_user_preference_api.exception;

public class ApplicationException extends RuntimeException{
    private final ErrorCode errorCode;

    public ApplicationException(ErrorCode errorCode, String message) {
        this.errorCode = errorCode;
        super(message);
    }

    public ApplicationException(ErrorCode errorCode, String message, Throwable ex) {
        this.errorCode = errorCode;
        super(message, ex);
    }

    public ErrorCode getErrorCode() {
        return this.errorCode;
    }
}

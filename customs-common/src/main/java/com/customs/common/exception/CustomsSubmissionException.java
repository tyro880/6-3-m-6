package com.customs.common.exception;

public class CustomsSubmissionException extends BusinessException {

    public CustomsSubmissionException(String message) {
        super(502, message);
    }
}

package com.customs.common.exception;

public class DeclarationStateException extends BusinessException {

    public DeclarationStateException(String message) {
        super(409, message);
    }
}

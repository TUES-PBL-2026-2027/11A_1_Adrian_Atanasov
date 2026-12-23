package com.boardvault.domain.exception;

public final class InvalidOperationException extends BoardVaultException {

    private static final long serialVersionUID = 1L;

    public InvalidOperationException(String message) {
        super(message);
    }
}

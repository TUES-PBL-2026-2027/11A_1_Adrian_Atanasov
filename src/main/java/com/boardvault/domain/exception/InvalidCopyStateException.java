package com.boardvault.domain.exception;

public final class InvalidCopyStateException extends BoardVaultException {

    private static final long serialVersionUID = 1L;

    public InvalidCopyStateException(String message) {
        super(message);
    }
}

package com.boardvault.domain.exception;

public final class DuplicateResourceException extends BoardVaultException {

    private static final long serialVersionUID = 1L;

    public DuplicateResourceException(String message) {
        super(message);
    }
}

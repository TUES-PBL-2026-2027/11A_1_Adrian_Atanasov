package com.boardvault.domain.exception;

public final class EntityNotFoundException extends BoardVaultException {

    private static final long serialVersionUID = 1L;

    public EntityNotFoundException(String message) {
        super(message);
    }
}

package com.boardvault.domain.exception;

/**
 * Базово изключение за всички нарушения на бизнес правилата в BoardVault.
 */
public abstract class BoardVaultException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    protected BoardVaultException(String message) {
        super(message);
    }

    protected BoardVaultException(String message, Throwable cause) {
        super(message, cause);
    }
}

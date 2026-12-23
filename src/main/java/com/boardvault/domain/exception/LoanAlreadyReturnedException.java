package com.boardvault.domain.exception;

public final class LoanAlreadyReturnedException extends BoardVaultException {

    private static final long serialVersionUID = 1L;

    public LoanAlreadyReturnedException(String message) {
        super(message);
    }
}

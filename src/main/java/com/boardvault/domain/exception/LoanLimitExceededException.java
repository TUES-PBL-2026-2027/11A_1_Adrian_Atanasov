package com.boardvault.domain.exception;

public final class LoanLimitExceededException extends BoardVaultException {

    private static final long serialVersionUID = 1L;

    public LoanLimitExceededException(String message) {
        super(message);
    }
}

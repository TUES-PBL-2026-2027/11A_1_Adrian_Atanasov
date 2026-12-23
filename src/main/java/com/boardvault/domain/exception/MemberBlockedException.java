package com.boardvault.domain.exception;

public final class MemberBlockedException extends BoardVaultException {

    private static final long serialVersionUID = 1L;

    public MemberBlockedException(String message) {
        super(message);
    }
}

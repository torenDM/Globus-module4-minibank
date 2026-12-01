package com.minibank.exception;

public class AccountNotFoundException extends IllegalArgumentException {

    public AccountNotFoundException(long accountId) {
        super("Account not found: " + accountId);
    }

}

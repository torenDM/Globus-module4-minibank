package com.minibank.exception;

public class InsufficientFundsException extends IllegalStateException {

    public InsufficientFundsException(long accountId) {
        super("Insufficient funds on account " + accountId);
    }

}

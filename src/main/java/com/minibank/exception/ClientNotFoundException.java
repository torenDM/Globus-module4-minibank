package com.minibank.exception;

public class ClientNotFoundException extends IllegalArgumentException {

    public ClientNotFoundException(long clientId) {
        super("Client not found: " + clientId);
    }

}
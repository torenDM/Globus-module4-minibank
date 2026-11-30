package com.minibank;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.Map;

final class CreateAccountHandler implements HttpHandler {
    private final BankService bank;

    CreateAccountHandler(BankService bank) {
        this.bank = bank;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            if (!HttpSupport.requirePost(exchange, "Используй POST")) {
                return;
            }

            CreateAccountRequest request;
            try {
                request = HttpSupport.readJson(exchange, CreateAccountRequest.class);
            } catch (JsonProcessingException e) {
                HttpSupport.sendJson(exchange, 400, Map.of("error", "Некорректный JSON"));
                return;
            }

            if (request == null || request.clientId() == null || request.clientId() <= 0
                    || request.accountNumber() == null || request.accountNumber().isBlank()) {
                HttpSupport.sendJson(exchange, 400, Map.of("error", "Укажи ID клиента и номер счёта"));
                return;
            }

            try {
                Account account = bank.openAccount(request.clientId(), request.accountNumber());
                HttpSupport.sendJson(exchange, 201, account);
            } catch (BankService.ClientNotFoundException e) {
                HttpSupport.sendJson(exchange, 404, Map.of("error", e.getMessage()));
            } catch (IllegalStateException e) {
                HttpSupport.sendJson(exchange, 500, Map.of("error", "Не удалось открыть счёт"));
            }
        }
    }

    private record CreateAccountRequest(Long clientId, String accountNumber) {
    }

}

package com.minibank;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.Map;

final class CreateClientHandler implements HttpHandler {
    private final BankService bank;

    CreateClientHandler(BankService bank) {
        this.bank = bank;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            if (!HttpSupport.requirePost(exchange, "Используй POST")) {
                return;
            }

            CreateClientRequest request;
            try {
                request = HttpSupport.readJson(exchange, CreateClientRequest.class);
            } catch (JsonProcessingException e) {
                HttpSupport.sendJson(exchange, 400, Map.of("error", "Некорректный JSON"));
                return;
            }

            if (request == null || request.name() == null || request.name().isBlank()
                    || request.email() == null || request.email().isBlank()) {
                HttpSupport.sendJson(exchange, 400, Map.of("error", "Укажи имя и email"));
                return;
            }

            try {
                Client client = bank.registerClient(request.name(), request.email());
                HttpSupport.sendJson(exchange, 201, client);
            } catch (IllegalStateException e) {
                HttpSupport.sendJson(exchange, 500, Map.of("error", "Не удалось создать клиента"));
            }
        }
    }

    private record CreateClientRequest(String name, String email) {
    }
}

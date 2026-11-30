package com.minibank;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.Map;
import java.math.BigDecimal;

final class TransferHandler implements HttpHandler {
    private final BankService bank;

    TransferHandler(BankService bank) {
        this.bank = bank;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
            try (exchange) {
                if (!HttpSupport.requirePost(exchange, "Используй POST /transfer")) {
                    return;
                }
                TransferRequest request;

                try {
                    request = HttpSupport.readJson(exchange, TransferRequest.class);
                } catch (JsonProcessingException e) {
                    HttpSupport.sendJson(exchange, 400, Map.of("error", "Некорректный JSON"));
                    return;
                }

                if (request == null || request.fromAccountId() == null
                        || request.toAccountId() == null || request.amount() == null) {
                    HttpSupport.sendJson(exchange, 400, Map.of("error", "Укажи оба счёта и сумму"));
                    return;
                }

                if (request.amount().signum() <= 0) {
                    HttpSupport.sendJson(exchange, 400, Map.of("error", "Сумма должна быть больше нуля"));
                    return;
                }

                try {
                    bank.transfer(request.fromAccountId(), request.toAccountId(), request.amount());
                    HttpSupport.sendJson(exchange, 200, Map.of("message", "Перевод выполнен"));
                } catch (BankService.AccountNotFoundException e) {
                    HttpSupport.sendJson(exchange, 404, Map.of("error", e.getMessage()));
                } catch (BankService.InsufficientFundsException e) {
                    HttpSupport.sendJson(exchange, 409, Map.of("error", e.getMessage()));
                } catch (IllegalStateException e) {
                    HttpSupport.sendJson(exchange, 500, Map.of("error", "Не удалось выполнить перевод"));
                }
            }
    }

    private record TransferRequest(Long fromAccountId, Long toAccountId, BigDecimal amount) {
    }

}
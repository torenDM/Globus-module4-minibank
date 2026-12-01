package com.minibank.controller;

import com.minibank.exception.AccountNotFoundException;
import com.minibank.exception.InsufficientFundsException;
import com.minibank.service.TransferService;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@RestController
public class TransferController {
    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping("/transfer")
    public ResponseEntity<Map<String, String>> transfer(
            @RequestBody(required = false) TransferRequest request) {
        if (request == null || request.fromAccountId() == null
                || request.toAccountId() == null || request.amount() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Укажи оба счёта и сумму"));
        }

        if (request.amount().signum() <= 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "Сумма должна быть больше нуля"));
        }

        try {
            transferService.transfer(request.fromAccountId(), request.toAccountId(), request.amount());
            return ResponseEntity.ok(Map.of("message", "Перевод выполнен"));
        } catch (AccountNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        } catch (InsufficientFundsException e) {
            return ResponseEntity.status(409).body(Map.of("error", e.getMessage()));
        } catch (DataAccessException e) {
            return ResponseEntity.status(500).body(Map.of("error", "Не удалось выполнить перевод"));
        }
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> invalidJson() {
        return ResponseEntity.badRequest().body(Map.of("error", "Некорректный JSON"));
    }

    private record TransferRequest(Long fromAccountId, Long toAccountId, BigDecimal amount) {
    }
}
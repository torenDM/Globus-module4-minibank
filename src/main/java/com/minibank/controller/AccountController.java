package com.minibank.controller;

import com.minibank.model.Account;
import com.minibank.exception.ClientNotFoundException;
import com.minibank.service.AccountService;
import com.minibank.service.ClientService;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
public class AccountController {

    private final AccountService accountService;
    private final ClientService clientService;

    public AccountController(AccountService accountService, ClientService clientService) {
        this.accountService = accountService;
        this.clientService = clientService;
    }

    @PostMapping("/accounts")
    public ResponseEntity<?> openAccount(@RequestBody(required = false) CreateAccountRequest request) {
        if (request == null || request.clientId() == null || request.clientId() <= 0
                || request.accountNumber() == null || request.accountNumber().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Укажи ID клиента и номер счёта"));
        }

        try {
            Account account = accountService.openAccount(request.clientId(), request.accountNumber());
            return ResponseEntity.status(HttpStatus.CREATED).body(AccountResponse.from(account));
        } catch (DataAccessException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Не удалось открыть счёт"));
        }
    }

    @GetMapping("/clients/{clientId}/accounts")
    public List<AccountResponse> getAccounts(@PathVariable("clientId") Long clientId) {
        return clientService.getAccounts(clientId).stream()
                .map(AccountResponse::from)
                .toList();
    }

    @ExceptionHandler(ClientNotFoundException.class)
    public ResponseEntity<?> clientNotFound(ClientNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> invalidJson() {
        return ResponseEntity.badRequest().body(Map.of("error", "Некорректный JSON"));
    }

    private record CreateAccountRequest(Long clientId, String accountNumber) {
    }

    private record AccountResponse(Long id, Long clientId, String accountNumber, BigDecimal balance) {
        static AccountResponse from(Account account) {
            return new AccountResponse(
                    account.getId(), account.getClientId(),
                    account.getAccountNumber(), account.getBalance());
        }
    }
}
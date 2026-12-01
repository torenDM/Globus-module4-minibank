package com.minibank.service;

import com.minibank.model.Account;
import com.minibank.model.Client;
import com.minibank.exception.ClientNotFoundException;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.ClientRepository;
import org.springframework.stereotype.Service;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final ClientRepository clientRepository;

    public AccountService(AccountRepository accountRepository, ClientRepository clientRepository) {
        this.accountRepository = accountRepository;
        this.clientRepository = clientRepository;
    }

    public Account openAccount(Long clientId, String accountNumber) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ClientNotFoundException(clientId));
        return accountRepository.save(new Account(client, accountNumber));
    }
}
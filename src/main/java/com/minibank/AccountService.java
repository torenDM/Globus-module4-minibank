package com.minibank;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {
    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private ClientService clientService;

    public Account openAccount(Long clientId, String accountNumber) {
        Client client = clientService.getClient(clientId);
        return accountRepository.save(new Account(client, accountNumber));
    }

    public List<Account> findAccountsByClientId(Long clientId) {
        return accountRepository.findByClient_Id(clientId);
    }
}
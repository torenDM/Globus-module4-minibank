package com.minibank;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClientService {
    private final ClientRepository clientRepository;
    private final AccountRepository accountRepository;

    public ClientService(ClientRepository clientRepository, AccountRepository accountRepository) {
        this.clientRepository = clientRepository;
        this.accountRepository = accountRepository;
    }

    public Client registerClient(String name, String email) {
        return clientRepository.save(new Client(name, email));
    }

    public Client getClient(Long clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new BankService.ClientNotFoundException(clientId));
    }

    public List<Account> getAccounts(Long clientId) {
        getClient(clientId);
        return accountRepository.findByClient_Id(clientId);
    }
}
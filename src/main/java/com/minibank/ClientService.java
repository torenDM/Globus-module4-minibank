package com.minibank;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ClientService {
    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private AccountService accountService;

    public Client registerClient(String name, String email) {
        return clientRepository.save(new Client(name, email));
    }


    public Client getClient(Long clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new BankService.ClientNotFoundException(clientId));
    }

    public List<Account> getAccounts(Long clientId) {
        getClient(clientId);
        return accountService.findAccountsByClientId(clientId);
    }
}
package com.minibank.service;

import com.minibank.model.Account;
import com.minibank.model.Client;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.ClientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private AccountRepository accountRepository;

    @Test
    void shouldLoadClientAccountsThroughRepository() {
        ClientService clientService = new ClientService(clientRepository, accountRepository);
        long clientId = 1L;
        Client client = new Client("Иван", "ivan@example.test");
        Account account = new Account(client, "TEST-001");

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(client));
        when(accountRepository.findByClient_Id(clientId)).thenReturn(List.of(account));

        List<Account> accounts = clientService.getAccounts(clientId);

        assertEquals(List.of(account), accounts);
        verify(clientRepository).findById(clientId);
        verify(accountRepository).findByClient_Id(clientId);
        verifyNoMoreInteractions(clientRepository, accountRepository);
    }
}
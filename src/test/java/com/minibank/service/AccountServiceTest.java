package com.minibank.service;

import com.minibank.exception.ClientNotFoundException;
import com.minibank.exception.InsufficientFundsException;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.ClientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    void shouldRejectOpeningAccountForMissingClient() {
        long clientId = 999_999L;
        when(clientRepository.findById(clientId)).thenReturn(Optional.empty());

        assertThrows(ClientNotFoundException.class,
                () -> accountService.openAccount(clientId, "TEST-001"));

        verify(clientRepository).findById(clientId);
        verifyNoInteractions(accountRepository);
    }

    @Test
    void shouldDebitWhenFundsAreSufficient() {
        long accountId = 1L;
        BigDecimal amount = new BigDecimal("25.00");
        when(accountRepository.debitIfEnough(accountId, amount)).thenReturn(1);

        accountService.debit(accountId, amount);

        verify(accountRepository).debitIfEnough(accountId, amount);
    }

    @Test
    void shouldRejectDebitWhenFundsAreInsufficient() {
        long accountId = 1L;
        BigDecimal amount = new BigDecimal("25.00");
        when(accountRepository.debitIfEnough(accountId, amount)).thenReturn(0);
        when(accountRepository.existsById(accountId)).thenReturn(true);

        assertThrows(InsufficientFundsException.class,
                () -> accountService.debit(accountId, amount));
    }
}
package com.minibank.service;

import com.minibank.config.MiniBankProperties;
import com.minibank.exception.AccountNotFoundException;
import com.minibank.exception.InsufficientFundsException;
import com.minibank.model.Account;
import com.minibank.model.Transaction;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
class TransferServiceTest {

    private static final Long SENDER_ID = 1L;
    private static final Long RECIPIENT_ID = 2L;
    private static final BigDecimal AMOUNT = new BigDecimal("25.00");
    private static final BigDecimal THRESHOLD = new BigDecimal("1000.00");

    @Mock
    private AccountService accountService;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private Account sender;

    @Mock
    private Account recipient;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private TransferService transferService;

    @BeforeEach
    void setUp() {
        transferService = new TransferService(
                accountRepository,
                transactionRepository,
                new MiniBankProperties(THRESHOLD),
                accountService,
                eventPublisher
        );
    }

    @Test
    void shouldTransferAndRecordBothTransactions() {
        mockSuccessfulTransfer(AMOUNT);
        when(sender.getId()).thenReturn(SENDER_ID);
        when(recipient.getId()).thenReturn(RECIPIENT_ID);

        transferService.transfer(SENDER_ID, RECIPIENT_ID, AMOUNT);

        verify(accountService).debit(SENDER_ID, AMOUNT);
        verify(accountRepository).changeBalance(RECIPIENT_ID, AMOUNT);

        var captor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository, times(2)).save(captor.capture());

        Transaction outgoing = captor.getAllValues().get(0);
        assertEquals(SENDER_ID, outgoing.getAccountId());
        assertEquals("TRANSFER_OUT", outgoing.getType());
        assertEquals(AMOUNT.negate(), outgoing.getAmount());

        Transaction incoming = captor.getAllValues().get(1);
        assertEquals(RECIPIENT_ID, incoming.getAccountId());
        assertEquals("TRANSFER_IN", incoming.getType());
        assertEquals(AMOUNT, incoming.getAmount());
    }

    @Test
    void shouldStopTransferWhenFundsAreInsufficient() {
        doThrow(new InsufficientFundsException(SENDER_ID))
                .when(accountService).debit(SENDER_ID, AMOUNT);

        assertThrows(InsufficientFundsException.class,
                () -> transferService.transfer(SENDER_ID, RECIPIENT_ID, AMOUNT));

        verifyNoInteractions(accountRepository, transactionRepository);
    }

    @Test
    void shouldRejectTransferToMissingRecipient() {
        when(accountRepository.findById(SENDER_ID)).thenReturn(Optional.of(sender));
        when(accountRepository.findById(RECIPIENT_ID)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class,
                () -> transferService.transfer(SENDER_ID, RECIPIENT_ID, AMOUNT));

        verify(accountService).debit(SENDER_ID, AMOUNT);
        verify(accountRepository).findById(SENDER_ID);
        verify(accountRepository).findById(RECIPIENT_ID);
        verifyNoMoreInteractions(accountRepository);
    }

    @Test
    void shouldLogTransferAboveThreshold(CapturedOutput output) {
        BigDecimal largeAmount = new BigDecimal("1500.00");
        mockSuccessfulTransfer(largeAmount);

        transferService.transfer(SENDER_ID, RECIPIENT_ID, largeAmount);

        assertTrue(output.getAll().contains(
                        "Запрос на крупный перевод: сумма=1500.00, порог=1000.00"),
                output::getAll);
    }

    private void mockSuccessfulTransfer(BigDecimal amount) {
        when(accountRepository.findById(SENDER_ID)).thenReturn(Optional.of(sender));
        when(accountRepository.findById(RECIPIENT_ID)).thenReturn(Optional.of(recipient));
        when(accountRepository.changeBalance(RECIPIENT_ID, amount)).thenReturn(1);
    }
}
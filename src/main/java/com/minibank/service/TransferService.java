package com.minibank.service;

import com.minibank.model.Account;
import com.minibank.model.Transaction;
import com.minibank.exception.AccountNotFoundException;
import com.minibank.exception.InsufficientFundsException;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public TransferService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        Account from = getAccount(fromId);
        if (from.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(fromId);
        }

        BigDecimal debit = amount.negate();
        changeBalance(fromId, debit);
        transactionRepository.save(new Transaction(from, debit, "TRANSFER_OUT"));

        Account to = getAccount(toId);
        changeBalance(toId, amount);
        transactionRepository.save(new Transaction(to, amount, "TRANSFER_IN"));
    }

    private Account getAccount(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
    }

    private void changeBalance(Long id, BigDecimal delta) {
        if (accountRepository.changeBalance(id, delta) == 0) {
            throw new AccountNotFoundException(id);
        }
    }
}
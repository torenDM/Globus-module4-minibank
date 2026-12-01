package com.minibank;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class TransferService {
    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        Account from = getAccount(fromId);
        if (from.getBalance().compareTo(amount) < 0) {
            throw new BankService.InsufficientFundsException(fromId);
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
                .orElseThrow(() -> new BankService.AccountNotFoundException(id));
    }

    private void changeBalance(Long id, BigDecimal delta) {
        if (accountRepository.changeBalance(id, delta) == 0) {
            throw new BankService.AccountNotFoundException(id);
        }
    }
}
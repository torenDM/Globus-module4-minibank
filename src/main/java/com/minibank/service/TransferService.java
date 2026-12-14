package com.minibank.service;

import com.minibank.model.Account;
import com.minibank.model.Transaction;
import com.minibank.exception.AccountNotFoundException;
import com.minibank.exception.InsufficientFundsException;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.TransactionRepository;
import com.minibank.config.MiniBankProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private static final Logger LOG = LoggerFactory.getLogger(TransferService.class);
    private final MiniBankProperties properties;
    private final AccountService accountService;

    public TransferService(AccountRepository accountRepository,
                           TransactionRepository transactionRepository,
                           MiniBankProperties properties,
                           AccountService accountService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.properties = properties;
        this.accountService = accountService;
    }

    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        accountService.debit(fromId, amount);
        Account from = getAccount(fromId);

        if (amount.compareTo(properties.largeTransferThreshold()) >= 0) {
            LOG.info("Запрос на крупный перевод: сумма={}, порог={}",
                    amount, properties.largeTransferThreshold());
        }

        transactionRepository.save(new Transaction(from, amount.negate(), "TRANSFER_OUT"));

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
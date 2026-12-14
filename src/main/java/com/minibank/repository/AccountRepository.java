package com.minibank.repository;

import com.minibank.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;


public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByClient_Id(Long clientId);
    Optional<Account> findByAccountNumber(String accountNumber);

    @Modifying
    @Transactional
    @Query("update Account a set a.balance = a.balance + :delta where a.id = :id")
    int changeBalance(@Param("id") Long id, @Param("delta") BigDecimal delta);

    @Modifying
    @Query("update Account a set a.balance = a.balance - :amount where a.id = :id and a.balance >= :amount")
    int debitIfEnough(@Param("id") Long id, @Param("amount") BigDecimal amount);
}
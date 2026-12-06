package com.minibank.repository;

import com.minibank.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findByEmail(String email);

    @Query("""
            SELECT c FROM Client c
            LEFT JOIN FETCH c.accounts
            WHERE c.id IN :ids
            ORDER BY c.id
            """)
    List<Client> findAllWithAccountsByIds(@Param("ids") List<Long> ids);
}
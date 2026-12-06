package com.minibank.demo;

import com.minibank.MiniBankApplication;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.ClientRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;

import java.util.List;
import java.util.Map;

public class FetchDemo {
    public static void main(String[] args) {
        var app = new SpringApplication(MiniBankApplication.class);
        app.setWebApplicationType(WebApplicationType.NONE);
        app.setDefaultProperties(Map.of("spring.jpa.show-sql", "true"));

        try (var context = app.run(args)) {
            var clients = context.getBean(ClientRepository.class);
            var accounts = context.getBean(AccountRepository.class);

            var client = clients.findByEmail("spring-624e3676@example.test")
                    .orElseThrow(() -> new IllegalStateException("Клиент с таким email не найден"));
            System.out.printf("findByEmail: клиент %d, %s%n", client.getId(), client.getName());

            var account = accounts.findByAccountNumber("SPR-990705ef")
                    .orElseThrow(() -> new IllegalStateException("Счёт с таким номером не найден"));
            System.out.printf("findByAccountNumber: счёт %d, баланс %s%n",
                    account.getId(), account.getBalance());

            System.out.println("--- Начало замера JOIN FETCH ---");
            for (var found : clients.findAllWithAccountsByIds(List.of(4L, 5L, 6L))) {
                System.out.printf("Клиент %d — счетов %d%n",
                        found.getId(), found.getAccounts().size());
            }
            System.out.println("--- Конец замера JOIN FETCH ---");
        }
    }
}
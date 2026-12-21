package com.minibank;

import com.minibank.model.Account;
import com.minibank.model.Client;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.apache.kafka.clients.producer.Producer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:minibank-transfer;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@Sql(
        statements = "ALTER TABLE transactions ALTER COLUMN transaction_date SET DEFAULT CURRENT_TIMESTAMP",
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS
)
class TransferIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private JdbcTemplate jdbc;

    @MockitoBean
    private Producer<String, String> producer;

    private long senderId;
    private long recipientId;

    @BeforeEach
    void createAccounts() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Client client = clientRepository.save(
                new Client("Test Client", "transfer-" + suffix + "@example.test"));

        Account sender = new Account(client, "IT-OUT-" + suffix);
        sender.setBalance(new BigDecimal("100.00"));

        senderId = accountRepository.save(sender).getId();
        recipientId = accountRepository.save(new Account(client, "IT-IN-" + suffix)).getId();
    }

    @Test
    void shouldCommitSuccessfulTransfer() throws Exception {
        transfer(recipientId, 25).andExpect(status().isOk());

        assertThat(balanceOf(senderId)).isEqualByComparingTo("75.00");
        assertThat(balanceOf(recipientId)).isEqualByComparingTo("25.00");
        assertThat(transactionCount(senderId)).isEqualTo(1);
        assertThat(transactionCount(recipientId)).isEqualTo(1);
    }

    @Test
    void shouldRejectTransferWhenFundsAreInsufficient() throws Exception {
        transfer(recipientId, 125).andExpect(status().isConflict());

        assertThat(balanceOf(senderId)).isEqualByComparingTo("100.00");
        assertThat(balanceOf(recipientId)).isEqualByComparingTo("0.00");
        assertThat(transactionCount(senderId)).isZero();
        assertThat(transactionCount(recipientId)).isZero();
    }

    @Test
    void shouldRollBackDebitWhenRecipientIsMissing() throws Exception {
        transfer(Long.MAX_VALUE, 25).andExpect(status().isNotFound());

        assertThat(balanceOf(senderId)).isEqualByComparingTo("100.00");
        assertThat(transactionCount(senderId)).isZero();
    }

    private ResultActions transfer(long toAccountId, int amount) throws Exception {
        return mockMvc.perform(post("/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fromAccountId": %d, "toAccountId": %d, "amount": %d}
                        """.formatted(senderId, toAccountId, amount)));
    }

    private BigDecimal balanceOf(long accountId) {
        return jdbc.queryForObject("SELECT balance FROM accounts WHERE id = ?", BigDecimal.class, accountId);
    }

    private long transactionCount(long accountId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM transactions WHERE account_id = ?", Long.class, accountId);
    }
}
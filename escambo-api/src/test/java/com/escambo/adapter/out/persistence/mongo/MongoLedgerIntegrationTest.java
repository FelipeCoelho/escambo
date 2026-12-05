package com.escambo.adapter.out.persistence.mongo;

import com.escambo.domain.coin.Cu;
import com.escambo.domain.coin.LedgerEntry;
import com.escambo.domain.shared.ConflictException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Livro-razão contra MongoDB real; ignorado quando o Docker não está disponível. */
@DataMongoTest(properties = "spring.data.mongodb.auto-index-creation=true")
@Testcontainers(disabledWithoutDocker = true)
@Import(MongoLedgerRepositoryAdapter.class)
@ActiveProfiles("test")
class MongoLedgerIntegrationTest {

    @Container
    @ServiceConnection
    static final MongoDBContainer MONGO = new MongoDBContainer("mongo:8.0.4");

    @Autowired
    private MongoLedgerRepositoryAdapter ledger;

    @Test
    void saldoEASomaDoLivroRazaoEIndiceUnicoImpedeLiquidacaoDupla() {
        var entries = LedgerEntry.settlement("t-1", "maria", "joao", Cu.of("32.50"), "Conserto", Instant.now());
        ledger.append(entries);

        assertThat(ledger.balanceOf("joao")).isEqualTo(Cu.of("32.50"));
        assertThat(ledger.balanceOf("maria")).isEqualTo(Cu.of("-32.50"));
        assertThat(ledger.totalSum()).isEqualTo(Cu.ZERO);
        assertThatThrownBy(() -> ledger.append(LedgerEntry.settlement("t-1", "maria", "joao", Cu.of(32), "x",
                Instant.now()))).isInstanceOf(ConflictException.class);
    }
}

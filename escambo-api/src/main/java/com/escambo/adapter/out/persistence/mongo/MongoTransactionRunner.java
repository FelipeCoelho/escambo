package com.escambo.adapter.out.persistence.mongo;

import com.mongodb.MongoException;
import com.escambo.application.port.out.TransactionRunner;
import com.escambo.domain.shared.ConflictException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Transação multi-documento (exige replica set). Conflitos transitórios de
 * escrita são repetidos algumas vezes antes de virar 409 para o cliente.
 */
@Component
@Profile("!inmemory")
@RequiredArgsConstructor
class MongoTransactionRunner implements TransactionRunner {

    private static final int MAX_ATTEMPTS = 3;
    private static final String TRANSIENT_LABEL = "TransientTransactionError";

    private final TransactionTemplate transactionTemplate;

    @Override
    public <T> T inTransaction(Supplier<T> work) {
        return attempt(work, 1);
    }

    private <T> T attempt(Supplier<T> work, int attemptNumber) {
        try {
            return transactionTemplate.execute(status -> work.get());
        } catch (DataAccessException failure) {
            Optional.of(failure).filter(MongoTransactionRunner::isTransient)
                    .orElseThrow(() -> failure);
            Optional.of(attemptNumber).filter(number -> number < MAX_ATTEMPTS)
                    .orElseThrow(() -> new ConflictException("Operação concorrente na carteira; tente novamente"));
            return attempt(work, attemptNumber + 1);
        }
    }

    private static boolean isTransient(DataAccessException failure) {
        return failure.getMostSpecificCause() instanceof MongoException mongo
                && (mongo.hasErrorLabel(TRANSIENT_LABEL) || mongo.getCode() == 112);
    }
}

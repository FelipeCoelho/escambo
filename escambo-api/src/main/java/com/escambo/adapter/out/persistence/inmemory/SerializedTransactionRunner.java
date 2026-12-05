package com.escambo.adapter.out.persistence.inmemory;

import com.escambo.application.port.out.AccountLock;
import com.escambo.application.port.out.TransactionRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * Sem banco real: serializa as operações compostas num único lock, o que
 * também cobre a trava por conta (AccountLock vira no-op).
 */
@Component
@Profile("inmemory")
public class SerializedTransactionRunner implements TransactionRunner, AccountLock {

    private final ReentrantLock lock = new ReentrantLock();

    @Override
    public <T> T inTransaction(Supplier<T> work) {
        lock.lock();
        try {
            return work.get();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void lock(String accountId) {
        // Já protegido pelo lock global de inTransaction.
    }
}

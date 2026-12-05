package com.escambo.application.port.out;

/**
 * Serializa operações concorrentes sobre a mesma carteira dentro da
 * transação corrente, para que duas compras simultâneas não furem o limite.
 */
public interface AccountLock {

    void lock(String accountId);
}

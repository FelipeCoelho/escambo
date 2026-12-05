package com.escambo.application.port.out;

import java.util.function.Supplier;

/** Executa escritas compostas de forma atômica (RN04) sem acoplar o núcleo ao framework. */
public interface TransactionRunner {

    <T> T inTransaction(Supplier<T> work);
}

package com.escambo.domain.coin;

/**
 * Carteira calculada, nunca editada à mão (regra de ouro): saldo é a soma do
 * livro-razão; reservado é a soma das trocas em aberto como comprador.
 */
public record Wallet(String memberId, Cu balance, Cu reserved, Cu creditLimit) {

    /** Saldo disponível = saldo liquidado − reservado. */
    public Cu available() {
        return balance.minus(reserved);
    }

    /** Piso permitido para o disponível (ex.: −50 CU). */
    public Cu floor() {
        return creditLimit.negate();
    }

    /** RN06: o saldo devedor não pode ultrapassar o limite autorizado. */
    public boolean canReserve(Cu price) {
        return available().minus(price).isAtLeast(floor());
    }

    public boolean isAtLimit() {
        return !available().minus(Cu.of("0.01")).isAtLeast(floor());
    }
}

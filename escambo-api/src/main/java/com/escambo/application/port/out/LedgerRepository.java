package com.escambo.application.port.out;

import com.escambo.domain.coin.Cu;
import com.escambo.domain.coin.LedgerEntry;
import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.shared.PageResult;

import java.util.List;

/**
 * Livro-razão append-only. A implementação deve rejeitar um segundo
 * lançamento da mesma troca para a mesma conta (RN05).
 */
public interface LedgerRepository {

    void append(List<LedgerEntry> entries);

    Cu balanceOf(String accountId);

    PageResult<LedgerEntry> statementOf(String accountId, PageQuery pageQuery);

    /** Soma de todos os lançamentos — em crédito mútuo puro deve ser sempre zero. */
    Cu totalSum();

    long countEntries();
}

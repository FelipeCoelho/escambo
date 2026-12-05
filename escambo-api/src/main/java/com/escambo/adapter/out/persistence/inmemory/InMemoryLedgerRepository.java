package com.escambo.adapter.out.persistence.inmemory;

import com.escambo.application.port.out.LedgerRepository;
import com.escambo.domain.coin.Cu;
import com.escambo.domain.coin.LedgerEntry;
import com.escambo.domain.shared.ConflictException;
import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.shared.PageResult;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
@Profile("inmemory")
public class InMemoryLedgerRepository implements LedgerRepository {

    private final List<LedgerEntry> entries = new CopyOnWriteArrayList<>();

    /** Mesma garantia do índice único do banco: uma troca liquida uma única vez por conta (RN05). */
    @Override
    public synchronized void append(List<LedgerEntry> newEntries) {
        newEntries.stream()
                .filter(entry -> entries.stream().anyMatch(existing -> existing.tradeId().equals(entry.tradeId())
                        && existing.accountId().equals(entry.accountId())))
                .findAny()
                .ifPresent(duplicate -> {
                    throw new ConflictException("Troca já liquidada");
                });
        entries.addAll(newEntries);
    }

    @Override
    public Cu balanceOf(String accountId) {
        return entries.stream().filter(entry -> entry.accountId().equals(accountId))
                .map(LedgerEntry::amount).reduce(Cu.ZERO, Cu::plus);
    }

    @Override
    public PageResult<LedgerEntry> statementOf(String accountId, PageQuery pageQuery) {
        var ordered = entries.stream().filter(entry -> entry.accountId().equals(accountId))
                .sorted(Comparator.comparing(LedgerEntry::createdAt).reversed())
                .toList();
        return InMemoryPages.page(ordered, pageQuery);
    }

    @Override
    public Cu totalSum() {
        return entries.stream().map(LedgerEntry::amount).reduce(Cu.ZERO, Cu::plus);
    }

    @Override
    public long countEntries() {
        return entries.size();
    }
}

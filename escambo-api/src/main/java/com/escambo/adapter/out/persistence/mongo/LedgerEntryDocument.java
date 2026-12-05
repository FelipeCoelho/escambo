package com.escambo.adapter.out.persistence.mongo;

import com.escambo.domain.coin.Cu;
import com.escambo.domain.coin.LedgerEntry;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.time.Instant;

/** Índice único (tradeId, accountId): a mesma troca nunca é liquidada duas vezes (RN05). */
@Document("ledger_entries")
@CompoundIndexes({
        @CompoundIndex(name = "uma_liquidacao_por_conta", def = "{'tradeId': 1, 'accountId': 1}", unique = true),
        @CompoundIndex(name = "extrato", def = "{'accountId': 1, 'createdAt': -1}")
})
record LedgerEntryDocument(@Id String id, String accountId, String tradeId,
                           @Field(targetType = FieldType.DECIMAL128) BigDecimal amount, String description,
                           Instant createdAt) {

    static LedgerEntryDocument from(LedgerEntry entry) {
        return new LedgerEntryDocument(entry.id(), entry.accountId(), entry.tradeId(), entry.amount().amount(),
                entry.description(), entry.createdAt());
    }

    LedgerEntry toDomain() {
        return new LedgerEntry(id, accountId, tradeId, new Cu(amount), description, createdAt);
    }
}

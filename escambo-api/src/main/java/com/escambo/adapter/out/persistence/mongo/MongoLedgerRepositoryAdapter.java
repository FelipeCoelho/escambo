package com.escambo.adapter.out.persistence.mongo;

import com.escambo.application.port.out.LedgerRepository;
import com.escambo.domain.coin.Cu;
import com.escambo.domain.coin.LedgerEntry;
import com.escambo.domain.shared.ConflictException;
import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.shared.PageResult;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.bson.types.Decimal128;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@Component
@Profile("!inmemory")
@RequiredArgsConstructor
class MongoLedgerRepositoryAdapter implements LedgerRepository {

    private static final String COLLECTION = "ledger_entries";

    private final LedgerMongoRepository repository;
    private final MongoTemplate mongoTemplate;

    /** insert (nunca update): o livro-razão é somente de inclusão. */
    @Override
    public void append(List<LedgerEntry> entries) {
        try {
            repository.insert(entries.stream().map(LedgerEntryDocument::from).toList());
        } catch (DuplicateKeyException alreadySettled) {
            throw new ConflictException("Troca já liquidada");
        }
    }

    @Override
    public Cu balanceOf(String accountId) {
        return sum(Optional.of(Aggregation.match(Criteria.where("accountId").is(accountId))));
    }

    @Override
    public PageResult<LedgerEntry> statementOf(String accountId, PageQuery pageQuery) {
        return MongoPages.result(repository.findByAccountId(accountId,
                MongoPages.request(pageQuery, Sort.by(Sort.Direction.DESC, "createdAt"))), LedgerEntryDocument::toDomain);
    }

    @Override
    public Cu totalSum() {
        return sum(Optional.empty());
    }

    @Override
    public long countEntries() {
        return repository.count();
    }

    /** Saldo = soma do livro-razão, calculada no banco (aggregation pipeline $group/$sum). */
    private Cu sum(Optional<AggregationOperation> filter) {
        var stages = Stream.concat(filter.stream(), Stream.of(Aggregation.group().sum("amount").as("total"))).toList();
        var result = mongoTemplate.aggregate(Aggregation.newAggregation(stages), COLLECTION, Document.class)
                .getUniqueMappedResult();
        return Optional.ofNullable(result)
                .map(document -> document.get("total"))
                .map(MongoLedgerRepositoryAdapter::toBigDecimal)
                .map(Cu::new)
                .orElse(Cu.ZERO);
    }

    private static BigDecimal toBigDecimal(Object value) {
        return switch (value) {
            case Decimal128 decimal -> decimal.bigDecimalValue();
            case Number number -> new BigDecimal(number.toString());
            default -> BigDecimal.ZERO;
        };
    }
}

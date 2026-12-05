package com.escambo.adapter.out.persistence.mongo;

import com.escambo.application.port.out.AccountLock;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

/**
 * Escreve no documento de trava da conta dentro da transação: duas transações
 * concorrentes na mesma carteira geram WriteConflict e uma delas é repetida.
 */
@Component
@Profile("!inmemory")
@RequiredArgsConstructor
class MongoAccountLock implements AccountLock {

    private final MongoTemplate mongoTemplate;

    @Override
    public void lock(String accountId) {
        mongoTemplate.upsert(Query.query(Criteria.where("_id").is(accountId)), new Update().inc("version", 1),
                "account_locks");
    }
}

package com.escambo.adapter.out.persistence.mongo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

interface LedgerMongoRepository extends MongoRepository<LedgerEntryDocument, String> {

    Page<LedgerEntryDocument> findByAccountId(String accountId, Pageable pageable);
}

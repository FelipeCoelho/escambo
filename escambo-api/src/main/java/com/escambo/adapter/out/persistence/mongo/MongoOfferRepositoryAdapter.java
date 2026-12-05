package com.escambo.adapter.out.persistence.mongo;

import com.escambo.application.port.out.OfferRepository;
import com.escambo.domain.offer.Offer;
import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.shared.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@Component
@Profile("!inmemory")
@RequiredArgsConstructor
class MongoOfferRepositoryAdapter implements OfferRepository {

    private final OfferMongoRepository repository;
    private final MongoTemplate mongoTemplate;

    @Override
    public Optional<Offer> findById(String id) {
        return repository.findById(id).map(OfferDocument::toDomain);
    }

    @Override
    public Offer save(Offer offer) {
        return repository.save(OfferDocument.from(offer)).toDomain();
    }

    @Override
    public PageResult<Offer> searchActive(OfferFilter filter, PageQuery pageQuery) {
        var criteria = Criteria.where("active").is(true);
        filled(filter.categoryCode()).ifPresent(value -> criteria.and("categoryCode").is(value.toUpperCase()));
        filled(filter.neighborhood()).ifPresent(value -> criteria.and("neighborhood").regex(exact(value)));
        filled(filter.text()).ifPresent(value -> criteria.orOperator(
                Criteria.where("title").regex(contains(value)), Criteria.where("description").regex(contains(value))));
        var query = Query.query(criteria);
        var total = mongoTemplate.count(query, OfferDocument.class);
        var items = mongoTemplate.find(query.with(MongoPages.request(pageQuery, Sort.by(Sort.Direction.DESC,
                "createdAt"))), OfferDocument.class).stream().map(OfferDocument::toDomain).toList();
        return new PageResult<>(items, pageQuery.page(), pageQuery.size(), total);
    }

    @Override
    public List<Offer> findByOwner(String ownerId) {
        return repository.findByOwnerIdOrderByCreatedAtDesc(ownerId).stream().map(OfferDocument::toDomain).toList();
    }

    private static Optional<String> filled(String value) {
        return Optional.ofNullable(value).map(String::trim).filter(text -> !text.isEmpty());
    }

    private static Pattern exact(String value) {
        return Pattern.compile("^" + Pattern.quote(value) + "$", Pattern.CASE_INSENSITIVE);
    }

    private static Pattern contains(String value) {
        return Pattern.compile(Pattern.quote(value), Pattern.CASE_INSENSITIVE);
    }
}

package com.escambo.adapter.out.persistence.mongo;

import com.escambo.application.port.out.TradeRepository;
import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.shared.PageResult;
import com.escambo.domain.trade.Trade;
import com.escambo.domain.trade.TradeStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
@Profile("!inmemory")
@RequiredArgsConstructor
class MongoTradeRepositoryAdapter implements TradeRepository {

    private final TradeMongoRepository repository;

    @Override
    public Optional<Trade> findById(String id) {
        return repository.findById(id).map(TradeDocument::toDomain);
    }

    /** {@code @Version}: duas confirmações simultâneas → a segunda falha com conflito (409). */
    @Override
    public Trade save(Trade trade) {
        return repository.save(TradeDocument.from(trade)).toDomain();
    }

    @Override
    public PageResult<Trade> findByParticipant(String memberId, PageQuery pageQuery) {
        return MongoPages.result(repository.findByParticipant(memberId,
                MongoPages.request(pageQuery, Sort.by(Sort.Direction.DESC, "createdAt"))), TradeDocument::toDomain);
    }

    @Override
    public List<Trade> findHoldingCoinsAsBuyer(String buyerId) {
        return repository.findByBuyerIdAndStatusIn(buyerId, TradeStatus.HOLDS_COINS).stream()
                .map(TradeDocument::toDomain).toList();
    }

    @Override
    public List<Trade> findDeliveredUntil(Instant deliveredUntil) {
        return repository.findByStatusAndDeliveredAtLessThanEqual(TradeStatus.RESERVADA, deliveredUntil).stream()
                .map(TradeDocument::toDomain).toList();
    }

    @Override
    public PageResult<Trade> findByStatus(TradeStatus status, PageQuery pageQuery) {
        return MongoPages.result(repository.findByStatus(status,
                MongoPages.request(pageQuery, Sort.by("createdAt"))), TradeDocument::toDomain);
    }

    @Override
    public long countByStatus(TradeStatus status) {
        return repository.countByStatus(status);
    }
}

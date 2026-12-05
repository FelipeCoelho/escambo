package com.escambo.adapter.out.persistence.inmemory;

import com.escambo.application.port.out.TradeRepository;
import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.shared.PageResult;
import com.escambo.domain.trade.Trade;
import com.escambo.domain.trade.TradeStatus;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/** Guarda cópias: alterações só valem depois de save(), como num banco real. */
@Component
@Profile("inmemory")
public class InMemoryTradeRepository implements TradeRepository {

    private final Map<String, Trade> store = new ConcurrentHashMap<>();

    @Override
    public Optional<Trade> findById(String id) {
        return Optional.ofNullable(store.get(id)).map(InMemoryTradeRepository::copy);
    }

    @Override
    public Trade save(Trade trade) {
        store.put(trade.id(), copy(trade));
        return trade;
    }

    @Override
    public PageResult<Trade> findByParticipant(String memberId, PageQuery pageQuery) {
        return InMemoryPages.page(stream(trade -> trade.isParticipant(memberId)), pageQuery);
    }

    @Override
    public List<Trade> findHoldingCoinsAsBuyer(String buyerId) {
        return stream(trade -> trade.buyerId().equals(buyerId) && trade.holdsCoins());
    }

    @Override
    public List<Trade> findDeliveredUntil(Instant deliveredUntil) {
        return stream(trade -> trade.status() == TradeStatus.RESERVADA && trade.deliveredAt() != null
                && !trade.deliveredAt().isAfter(deliveredUntil));
    }

    @Override
    public PageResult<Trade> findByStatus(TradeStatus status, PageQuery pageQuery) {
        return InMemoryPages.page(stream(trade -> trade.status() == status), pageQuery);
    }

    @Override
    public long countByStatus(TradeStatus status) {
        return store.values().stream().filter(trade -> trade.status() == status).count();
    }

    private List<Trade> stream(Predicate<Trade> filter) {
        return store.values().stream()
                .filter(filter)
                .sorted(Comparator.comparing(Trade::createdAt).reversed())
                .map(InMemoryTradeRepository::copy)
                .toList();
    }

    private static Trade copy(Trade trade) {
        return new Trade(trade.id(), trade.offerId(), trade.offerTitle(), trade.buyerId(), trade.sellerId(),
                trade.price(), trade.status(), trade.deliveredAt(), trade.buyerRequestedCancel(),
                trade.sellerRequestedCancel(), trade.disputeReason(), trade.disputeOpenedBy(), trade.createdAt(),
                trade.closedAt(), trade.version());
    }
}

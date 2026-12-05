package com.escambo.application.port.out;

import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.shared.PageResult;
import com.escambo.domain.trade.Trade;
import com.escambo.domain.trade.TradeStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface TradeRepository {

    Optional<Trade> findById(String id);

    Trade save(Trade trade);

    PageResult<Trade> findByParticipant(String memberId, PageQuery pageQuery);

    /** Trocas em que o membro é comprador e os CU continuam bloqueados. */
    List<Trade> findHoldingCoinsAsBuyer(String buyerId);

    /** Trocas reservadas com entrega marcada até o instante informado (confirmação automática). */
    List<Trade> findDeliveredUntil(Instant deliveredUntil);

    PageResult<Trade> findByStatus(TradeStatus status, PageQuery pageQuery);

    long countByStatus(TradeStatus status);
}

package com.escambo.adapter.out.persistence.mongo;

import com.escambo.application.port.out.MessageRepository;
import com.escambo.domain.trade.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("!inmemory")
@RequiredArgsConstructor
class MongoMessageRepositoryAdapter implements MessageRepository {

    private final MessageMongoRepository repository;

    @Override
    public Message save(Message message) {
        return repository.save(MessageDocument.from(message)).toDomain();
    }

    @Override
    public List<Message> findByTrade(String tradeId) {
        return repository.findByTradeIdOrderBySentAtAsc(tradeId).stream().map(MessageDocument::toDomain).toList();
    }
}

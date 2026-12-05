package com.escambo.adapter.out.persistence.inmemory;

import com.escambo.application.port.out.MessageRepository;
import com.escambo.domain.trade.Message;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
@Profile("inmemory")
public class InMemoryMessageRepository implements MessageRepository {

    private final List<Message> messages = new CopyOnWriteArrayList<>();

    @Override
    public Message save(Message message) {
        messages.add(message);
        return message;
    }

    @Override
    public List<Message> findByTrade(String tradeId) {
        return messages.stream().filter(message -> message.tradeId().equals(tradeId))
                .sorted(Comparator.comparing(Message::sentAt)).toList();
    }
}

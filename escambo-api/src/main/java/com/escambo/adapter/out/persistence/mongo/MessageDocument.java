package com.escambo.adapter.out.persistence.mongo;

import com.escambo.domain.trade.Message;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document("messages")
@CompoundIndex(name = "chat", def = "{'tradeId': 1, 'sentAt': 1}")
record MessageDocument(@Id String id, String tradeId, String senderId, String text, Instant sentAt) {

    static MessageDocument from(Message message) {
        return new MessageDocument(message.id(), message.tradeId(), message.senderId(), message.text(),
                message.sentAt());
    }

    Message toDomain() {
        return new Message(id, tradeId, senderId, text, sentAt);
    }
}

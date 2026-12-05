package com.escambo.domain.trade;

import com.escambo.domain.shared.Guards;
import com.escambo.domain.shared.Ids;

import java.time.Instant;

/** Mensagem do chat da troca, para combinar dia e hora. */
public record Message(String id, String tradeId, String senderId, String text, Instant sentAt) {

    public static Message send(Trade trade, String senderId, String text, Instant now) {
        Guards.requireAllowed(trade.isParticipant(senderId), "Apenas as partes da troca podem conversar");
        return new Message(Ids.newId(), trade.id(), senderId, Guards.requireText(text, 1000, "Mensagem"), now);
    }
}

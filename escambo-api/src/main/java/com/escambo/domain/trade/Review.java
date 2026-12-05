package com.escambo.domain.trade;

import com.escambo.domain.shared.Guards;
import com.escambo.domain.shared.Ids;

import java.time.Instant;
import java.util.Optional;

/** Avaliação obrigatória das duas partes após a troca (regra 7). */
public record Review(String id, String tradeId, String authorId, String targetId, int rating, String comment,
                     Instant createdAt) {

    public static final int MIN_RATING = 1;
    public static final int MAX_RATING = 5;

    public Review {
        Guards.requireThat(rating >= MIN_RATING && rating <= MAX_RATING, "A nota deve ser de 1 a 5");
        Guards.requireAllowed(!authorId.equals(targetId), "Autoavaliação não é permitida");
        comment = Optional.ofNullable(comment).map(String::trim).orElse("");
        Guards.requireThat(comment.length() <= 500, "Comentário deve ter até 500 caracteres");
    }

    public static Review of(Trade trade, String authorId, int rating, String comment, Instant now) {
        Guards.requireAllowed(trade.isParticipant(authorId), "Apenas as partes da troca podem avaliar");
        Guards.requireThat(trade.status() == TradeStatus.CONCLUIDA, "Só é possível avaliar trocas concluídas");
        return new Review(Ids.newId(), trade.id(), authorId, trade.counterpartOf(authorId), rating, comment, now);
    }
}

package com.escambo.application.port.out;

import com.escambo.domain.trade.Message;

import java.util.List;

public interface MessageRepository {

    Message save(Message message);

    List<Message> findByTrade(String tradeId);
}

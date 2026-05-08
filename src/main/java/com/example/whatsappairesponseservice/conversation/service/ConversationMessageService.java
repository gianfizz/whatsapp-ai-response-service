package com.example.whatsappairesponseservice.conversation.service;

import com.example.whatsappairesponseservice.conversation.model.ConversationMessage;
import com.example.whatsappairesponseservice.conversation.model.ConversationSession;

import java.util.List;

public interface ConversationMessageService {

    boolean saveInbound(ConversationSession session, String content, String channel, String externalMessageId);

    void saveOutbound(ConversationSession session, String content);

    boolean isInboundAlreadyProcessed(String channel, String externalMessageId);

    List<ConversationMessage> findLatestBySessionId(Long sessionId, int limit);
}



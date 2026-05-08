package com.example.whatsappairesponseservice.conversation.service;

import com.example.whatsappairesponseservice.conversation.model.ConversationSession;

public interface ConversationMessageService {

    boolean saveInbound(ConversationSession session, String content, String channel, String externalMessageId);

    void saveOutbound(ConversationSession session, String content);

    boolean isInboundAlreadyProcessed(String channel, String externalMessageId);
}



package com.example.whatsappairesponseservice.conversation.service;

import com.example.whatsappairesponseservice.conversation.model.BotDecision;
import com.example.whatsappairesponseservice.conversation.model.ConversationSession;

public interface ConversationService {

    ConversationSession getOrCreate(String phoneNumber);

    void applyDecision(ConversationSession session, BotDecision decision);

    void markCustomerMessageNow(ConversationSession session);

    void markHumanNotifiedNow(ConversationSession session);
}



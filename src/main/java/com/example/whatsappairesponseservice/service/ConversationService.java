package com.example.whatsappairesponseservice.service;

import com.example.whatsappairesponseservice.model.BotDecision;
import com.example.whatsappairesponseservice.model.ConversationSession;

public interface ConversationService {

    ConversationSession getOrCreate(String phoneNumber);

    void applyDecision(ConversationSession session, BotDecision decision);
}

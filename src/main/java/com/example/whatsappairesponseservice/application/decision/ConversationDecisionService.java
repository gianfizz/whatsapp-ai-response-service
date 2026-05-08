package com.example.whatsappairesponseservice.application.decision;

import com.example.whatsappairesponseservice.conversation.decision.ConversationContext;
import com.example.whatsappairesponseservice.conversation.decision.ConversationDecision;

public interface ConversationDecisionService {
    ConversationDecision decide(ConversationContext context);
}

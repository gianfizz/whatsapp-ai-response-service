package com.example.whatsappairesponseservice.ai;

import com.example.whatsappairesponseservice.conversation.model.ConversationSession;
import com.example.whatsappairesponseservice.conversation.model.MessageAnalysis;

public interface MessageAnalyzer {

    MessageAnalysis analyze(String message, ConversationSession session);
}



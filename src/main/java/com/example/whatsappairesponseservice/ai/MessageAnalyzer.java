package com.example.whatsappairesponseservice.ai;

import com.example.whatsappairesponseservice.model.ConversationSession;
import com.example.whatsappairesponseservice.model.MessageAnalysis;

public interface MessageAnalyzer {

    MessageAnalysis analyze(String message, ConversationSession session);
}

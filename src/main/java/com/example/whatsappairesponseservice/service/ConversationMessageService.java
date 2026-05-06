package com.example.whatsappairesponseservice.service;

import com.example.whatsappairesponseservice.model.ConversationSession;

public interface ConversationMessageService {

    void saveInbound(ConversationSession session, String content);

    void saveOutbound(ConversationSession session, String content);
}

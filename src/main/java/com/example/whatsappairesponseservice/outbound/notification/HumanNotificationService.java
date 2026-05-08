package com.example.whatsappairesponseservice.outbound.notification;

import com.example.whatsappairesponseservice.conversation.model.ConversationSession;

public interface HumanNotificationService {

    void notifyAdvisor(ConversationSession session);

    void notifyAdvisorAboutNewCustomerMessage(ConversationSession session, String customerMessage);
}



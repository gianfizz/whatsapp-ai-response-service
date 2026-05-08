package com.example.whatsappairesponseservice.persistence.dao;

import com.example.whatsappairesponseservice.persistence.entity.ConversationMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationMessageDao extends JpaRepository<ConversationMessageEntity, Long> {

    boolean existsByChannelAndExternalMessageId(String channel, String externalMessageId);
}




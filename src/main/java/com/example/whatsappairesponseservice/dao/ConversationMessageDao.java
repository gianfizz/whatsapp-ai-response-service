package com.example.whatsappairesponseservice.dao;

import com.example.whatsappairesponseservice.entity.ConversationMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationMessageDao extends JpaRepository<ConversationMessageEntity, Long> {
}


package com.example.whatsappairesponseservice.dao;

import com.example.whatsappairesponseservice.entity.ConversationSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConversationSessionDao extends JpaRepository<ConversationSessionEntity, Long> {

    Optional<ConversationSessionEntity> findTopByPhoneNumberOrderByUpdatedAtDesc(String phoneNumber);
}

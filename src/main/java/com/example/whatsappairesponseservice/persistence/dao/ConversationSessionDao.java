package com.example.whatsappairesponseservice.persistence.dao;

import com.example.whatsappairesponseservice.conversation.state.ConversationState;
import com.example.whatsappairesponseservice.persistence.entity.ConversationSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface ConversationSessionDao extends JpaRepository<ConversationSessionEntity, Long> {

    @Query("""
            SELECT s
            FROM ConversationSessionEntity s
            WHERE s.phoneNumber = :phoneNumber
              AND (
                (s.state = :collectingState AND s.updatedAt > :collectingUpdatedAfter)
                OR (s.state = :readyForHumanState AND s.updatedAt > :readyForHumanUpdatedAfter)
                OR (s.state = :humanHandoffState AND s.updatedAt > :humanHandoffUpdatedAfter)
              )
            ORDER BY s.updatedAt DESC
            """)
    List<ConversationSessionEntity> findReusableByPhoneNumber(
            @Param("phoneNumber") String phoneNumber,
            @Param("collectingState") ConversationState collectingState,
            @Param("collectingUpdatedAfter") LocalDateTime collectingUpdatedAfter,
            @Param("readyForHumanState") ConversationState readyForHumanState,
            @Param("readyForHumanUpdatedAfter") LocalDateTime readyForHumanUpdatedAfter,
            @Param("humanHandoffState") ConversationState humanHandoffState,
            @Param("humanHandoffUpdatedAfter") LocalDateTime humanHandoffUpdatedAfter,
            Pageable pageable
    );
}



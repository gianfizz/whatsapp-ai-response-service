package com.example.whatsappairesponseservice.service.impl;

import com.example.whatsappairesponseservice.enums.ConversationState;
import com.example.whatsappairesponseservice.model.BotDecision;
import com.example.whatsappairesponseservice.model.ConversationSession;
import com.example.whatsappairesponseservice.repository.ConversationSessionModelRepository;
import com.example.whatsappairesponseservice.service.ConversationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ConversationServiceImpl implements ConversationService {

    private final ConversationSessionModelRepository repository;

    @Override
    public ConversationSession getOrCreate(String phoneNumber) {
        return repository.findLatestByPhoneNumber(phoneNumber)
                .orElseGet(() -> createNewSession(phoneNumber));
    }

    @Override
    public void applyDecision(ConversationSession session, BotDecision decision) {
        session.setState(decision.getNextState());
        session.setRequiresHuman(Boolean.TRUE.equals(decision.getRequiresHuman()));
        session.setSummaryForHuman(decision.getSummaryForHuman());
        session.setUpdatedAt(LocalDateTime.now());
        repository.save(session);
    }

    private ConversationSession createNewSession(String phoneNumber) {
        LocalDateTime now = LocalDateTime.now();
        ConversationSession session = ConversationSession.builder()
                .phoneNumber(phoneNumber)
                .state(ConversationState.COLLECTING_DATA)
                .requiresHuman(false)
                .createdAt(now)
                .updatedAt(now)
                .build();
        return repository.save(session);
    }
}

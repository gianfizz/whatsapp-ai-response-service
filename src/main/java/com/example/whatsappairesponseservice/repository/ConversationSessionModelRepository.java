package com.example.whatsappairesponseservice.repository;

import com.example.whatsappairesponseservice.dao.ConversationSessionDao;
import com.example.whatsappairesponseservice.mapper.ConversationSessionEntityMapper;
import com.example.whatsappairesponseservice.model.ConversationSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ConversationSessionModelRepository {

    private final ConversationSessionDao dao;
    private final ConversationSessionEntityMapper mapper;

    public Optional<ConversationSession> findLatestByPhoneNumber(String phoneNumber) {
        return dao.findTopByPhoneNumberOrderByUpdatedAtDesc(phoneNumber).map(mapper::toModel);
    }

    public ConversationSession save(ConversationSession session) {
        return mapper.toModel(dao.save(mapper.toEntity(session)));
    }
}

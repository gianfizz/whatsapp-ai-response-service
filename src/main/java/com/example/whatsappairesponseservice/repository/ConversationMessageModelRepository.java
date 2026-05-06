package com.example.whatsappairesponseservice.repository;

import com.example.whatsappairesponseservice.dao.ConversationMessageDao;
import com.example.whatsappairesponseservice.mapper.ConversationMessageEntityMapper;
import com.example.whatsappairesponseservice.model.ConversationMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ConversationMessageModelRepository {

    private final ConversationMessageDao dao;
    private final ConversationMessageEntityMapper mapper;

    public ConversationMessage save(ConversationMessage message) {
        return mapper.toModel(dao.save(mapper.toEntity(message)));
    }
}


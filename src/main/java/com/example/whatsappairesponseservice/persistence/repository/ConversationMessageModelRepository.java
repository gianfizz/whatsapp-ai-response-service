package com.example.whatsappairesponseservice.persistence.repository;

import com.example.whatsappairesponseservice.persistence.dao.ConversationMessageDao;
import com.example.whatsappairesponseservice.persistence.mapper.ConversationMessageEntityMapper;
import com.example.whatsappairesponseservice.conversation.model.ConversationMessage;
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

    public boolean existsByChannelAndExternalMessageId(String channel, String externalMessageId) {
        return dao.existsByChannelAndExternalMessageId(channel, externalMessageId);
    }
}




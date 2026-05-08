package com.example.whatsappairesponseservice.persistence.mapper;

import com.example.whatsappairesponseservice.persistence.entity.ConversationSessionEntity;
import com.example.whatsappairesponseservice.conversation.model.ConversationSession;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ConversationSessionEntityMapper {

    ConversationSession toModel(ConversationSessionEntity entity);

    ConversationSessionEntity toEntity(ConversationSession model);
}




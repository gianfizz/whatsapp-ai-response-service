package com.example.whatsappairesponseservice.mapper;

import com.example.whatsappairesponseservice.entity.ConversationSessionEntity;
import com.example.whatsappairesponseservice.model.ConversationSession;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ConversationSessionEntityMapper {

    ConversationSession toModel(ConversationSessionEntity entity);

    ConversationSessionEntity toEntity(ConversationSession model);
}


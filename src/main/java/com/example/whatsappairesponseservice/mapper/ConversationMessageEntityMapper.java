package com.example.whatsappairesponseservice.mapper;

import com.example.whatsappairesponseservice.entity.ConversationMessageEntity;
import com.example.whatsappairesponseservice.model.ConversationMessage;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ConversationMessageEntityMapper {

    ConversationMessageEntity toEntity(ConversationMessage model);

    ConversationMessage toModel(ConversationMessageEntity entity);
}


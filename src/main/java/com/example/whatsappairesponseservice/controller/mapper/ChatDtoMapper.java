package com.example.whatsappairesponseservice.controller.mapper;

import com.example.whatsappairesponseservice.controller.dto.ChatRequest;
import com.example.whatsappairesponseservice.controller.dto.ChatResponse;
import com.example.whatsappairesponseservice.conversation.model.ChatMessage;
import com.example.whatsappairesponseservice.conversation.model.ChatResult;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ChatDtoMapper {

    ChatMessage toModel(ChatRequest request);

    ChatResponse toDto(ChatResult result);
}




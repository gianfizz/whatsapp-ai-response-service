package com.example.whatsappairesponseservice.mapper;

import com.example.whatsappairesponseservice.dto.ChatRequest;
import com.example.whatsappairesponseservice.dto.ChatResponse;
import com.example.whatsappairesponseservice.model.ChatMessage;
import com.example.whatsappairesponseservice.model.ChatResult;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ChatDtoMapper {

    ChatMessage toModel(ChatRequest request);

    ChatResponse toDto(ChatResult result);
}


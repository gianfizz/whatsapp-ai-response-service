package com.example.whatsappairesponseservice.controller;

import com.example.whatsappairesponseservice.controller.dto.ChatRequest;
import com.example.whatsappairesponseservice.controller.dto.ChatResponse;
import com.example.whatsappairesponseservice.controller.mapper.ChatDtoMapper;
import com.example.whatsappairesponseservice.application.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/chat")
public class ChatController {

    private final ChatService chatService;
    private final ChatDtoMapper chatDtoMapper;

    @PostMapping("/test")
    public ChatResponse test(@Valid @RequestBody ChatRequest request) {
        return chatDtoMapper.toDto(chatService.handleMessage(chatDtoMapper.toModel(request)));
    }
}

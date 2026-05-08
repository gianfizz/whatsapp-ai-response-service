package com.example.whatsappairesponseservice.controller.dto;

import com.example.whatsappairesponseservice.conversation.state.ConversationState;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ChatResponse {

    private String reply;
    private ConversationState state;
    private Boolean requiresHuman;
}



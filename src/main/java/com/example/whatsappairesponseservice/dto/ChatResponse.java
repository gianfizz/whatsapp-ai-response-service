package com.example.whatsappairesponseservice.dto;

import com.example.whatsappairesponseservice.enums.ConversationState;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ChatResponse {

    private String reply;
    private ConversationState state;
    private Boolean requiresHuman;
}

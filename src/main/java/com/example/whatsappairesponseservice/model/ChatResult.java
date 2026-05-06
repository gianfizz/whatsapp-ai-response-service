package com.example.whatsappairesponseservice.model;

import com.example.whatsappairesponseservice.enums.ConversationState;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatResult {

    private String reply;
    private ConversationState state;
    private Boolean requiresHuman;
}


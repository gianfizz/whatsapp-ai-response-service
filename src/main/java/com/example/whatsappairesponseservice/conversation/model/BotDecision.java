package com.example.whatsappairesponseservice.conversation.model;

import com.example.whatsappairesponseservice.conversation.state.ConversationState;
import com.example.whatsappairesponseservice.conversation.state.Intent;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BotDecision {

    private String reply;
    private ConversationState nextState;
    private Intent intent;
    private Boolean requiresHuman;
    private Boolean shouldCreateLead;
    private String summaryForHuman;
}



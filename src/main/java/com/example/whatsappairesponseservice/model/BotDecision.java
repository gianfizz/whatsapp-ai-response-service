package com.example.whatsappairesponseservice.model;

import com.example.whatsappairesponseservice.enums.ConversationState;
import com.example.whatsappairesponseservice.enums.Intent;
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

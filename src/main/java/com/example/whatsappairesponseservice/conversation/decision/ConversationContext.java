package com.example.whatsappairesponseservice.conversation.decision;

import com.example.whatsappairesponseservice.conversation.model.ChatMessage;
import com.example.whatsappairesponseservice.conversation.model.ConversationSession;
import com.example.whatsappairesponseservice.conversation.state.ConversationState;
import com.example.whatsappairesponseservice.conversation.state.Intent;
import com.example.whatsappairesponseservice.conversation.state.RequiredField;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class ConversationContext {
    private ClinicContext clinic;
    private BotCapabilities botCapabilities;
    private ConversationSession currentSession;
    private ChatMessage currentMessage;
    private String lastBotMessage;
    private List<RecentConversationMessage> recentMessages;
    private Map<ConversationState, String> allowedStates;
    private List<Intent> allowedIntents;
    private List<String> requiredLeadFields;
    private List<String> mandatoryRules;
    private List<RequiredField> allowedWaitingFields;
}

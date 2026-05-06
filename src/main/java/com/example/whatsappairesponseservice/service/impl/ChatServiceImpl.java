package com.example.whatsappairesponseservice.service.impl;

import com.example.whatsappairesponseservice.ai.MessageAnalyzer;
import com.example.whatsappairesponseservice.ai.openai.OpenAiReplyService;
import com.example.whatsappairesponseservice.model.BotDecision;
import com.example.whatsappairesponseservice.model.ChatMessage;
import com.example.whatsappairesponseservice.model.ChatResult;
import com.example.whatsappairesponseservice.model.ConversationSession;
import com.example.whatsappairesponseservice.model.MessageAnalysis;
import com.example.whatsappairesponseservice.orchestrator.ConversationOrchestrator;
import com.example.whatsappairesponseservice.orchestrator.ConversationOrchestrator.OrchestrationResult;
import com.example.whatsappairesponseservice.service.ChatService;
import com.example.whatsappairesponseservice.service.ConversationMessageService;
import com.example.whatsappairesponseservice.service.ConversationService;
import com.example.whatsappairesponseservice.service.HumanNotificationService;
import com.example.whatsappairesponseservice.service.LeadService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ConversationService conversationService;
    private final ConversationMessageService messageService;
    private final MessageAnalyzer messageAnalyzer;
    private final ConversationOrchestrator orchestrator;
    private final OpenAiReplyService openAiReplyService;
    private final LeadService leadService;
    private final HumanNotificationService humanNotificationService;

    @Override
    public ChatResult handleMessage(ChatMessage request) {
        ConversationSession session = conversationService.getOrCreate(request.getPhoneNumber());

        messageService.saveInbound(session, request.getMessage());

        MessageAnalysis analysis = messageAnalyzer.analyze(request.getMessage(), session);

        OrchestrationResult orchestration = orchestrator.decideWithContext(session, analysis);
        BotDecision decision = orchestration.decision();

        conversationService.applyDecision(session, decision);

        BotDecision finalDecision = openAiReplyService.buildReply(session, analysis, decision, orchestration.missingField())
                .map(reply -> withReply(decision, reply))
                .orElse(decision);

        messageService.saveOutbound(session, finalDecision.getReply());

        if (Boolean.TRUE.equals(finalDecision.getShouldCreateLead())) {
            leadService.createOrUpdateFromSession(session);
        }

        if (Boolean.TRUE.equals(finalDecision.getRequiresHuman())) {
            humanNotificationService.notifyAdvisor(session);
        }

        return ChatResult.builder()
                .reply(finalDecision.getReply())
                .state(finalDecision.getNextState())
                .requiresHuman(finalDecision.getRequiresHuman())
                .build();
    }

    private BotDecision withReply(BotDecision decision, String reply) {
        return BotDecision.builder()
                .reply(reply)
                .nextState(decision.getNextState())
                .intent(decision.getIntent())
                .requiresHuman(decision.getRequiresHuman())
                .shouldCreateLead(decision.getShouldCreateLead())
                .summaryForHuman(decision.getSummaryForHuman())
                .build();
    }
}

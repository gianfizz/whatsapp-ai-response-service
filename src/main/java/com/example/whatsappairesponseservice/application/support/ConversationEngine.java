package com.example.whatsappairesponseservice.application.support;

import com.example.whatsappairesponseservice.ai.MessageAnalyzer;
import com.example.whatsappairesponseservice.conversation.model.BotDecision;
import com.example.whatsappairesponseservice.conversation.model.ConversationSession;
import com.example.whatsappairesponseservice.conversation.model.MessageAnalysis;
import com.example.whatsappairesponseservice.conversation.orchestration.ConversationOrchestrator;
import com.example.whatsappairesponseservice.conversation.orchestration.ConversationOrchestrator.OrchestrationResult;
import com.example.whatsappairesponseservice.conversation.service.ConversationService;
import com.example.whatsappairesponseservice.conversation.state.RequiredField;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ConversationEngine {

    private final MessageAnalyzer messageAnalyzer;
    private final ConversationOrchestrator conversationOrchestrator;
    private final ConversationService conversationService;

    public EngineResult analyzeDecideAndApply(ConversationSession session, String inboundMessage) {
        MessageAnalysis analysis = messageAnalyzer.analyze(inboundMessage, session);
        OrchestrationResult orchestration = conversationOrchestrator.decideWithContext(session, analysis);
        BotDecision decision = orchestration.decision();
        conversationService.applyDecision(session, decision);
        return new EngineResult(analysis, decision, orchestration.missingField());
    }

    public record EngineResult(
            MessageAnalysis analysis,
            BotDecision decision,
            RequiredField missingField
    ) {
    }
}

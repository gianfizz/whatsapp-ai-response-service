package com.example.whatsappairesponseservice.application.decision;

import com.example.whatsappairesponseservice.ai.MessageAnalyzer;
import com.example.whatsappairesponseservice.conversation.decision.ConversationContext;
import com.example.whatsappairesponseservice.conversation.decision.ConversationDecision;
import com.example.whatsappairesponseservice.conversation.decision.DecisionSource;
import com.example.whatsappairesponseservice.conversation.decision.ExtractedConversationData;
import com.example.whatsappairesponseservice.conversation.model.BotDecision;
import com.example.whatsappairesponseservice.conversation.model.MessageAnalysis;
import com.example.whatsappairesponseservice.conversation.orchestration.ConversationOrchestrator;
import com.example.whatsappairesponseservice.conversation.state.ContactPreference;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RuleBasedConversationDecisionService implements ConversationDecisionService {

    private final MessageAnalyzer messageAnalyzer;
    private final ConversationOrchestrator conversationOrchestrator;

    @Override
    public ConversationDecision decide(ConversationContext context) {
        MessageAnalysis analysis = messageAnalyzer.analyze(
                context.getCurrentMessage().getMessage(),
                context.getCurrentSession()
        );
        var orchestration = conversationOrchestrator.decideWithContext(context.getCurrentSession(), analysis);
        BotDecision decision = orchestration.decision();

        return ConversationDecision.builder()
                .source(DecisionSource.RULE_BASED)
                .intents(analysis.intentsOrPrimary())
                .nextState(decision.getNextState())
                .nextWaitingForField(orchestration.missingField())
                .extractedData(ExtractedConversationData.builder()
                        .customerName(analysis.getExtractedName())
                        .treatmentInterest(analysis.getTreatment())
                        .firstTime(analysis.getFirstTime())
                        .preferredTime(analysis.getPreferredTime())
                        .contactPreference(resolveContactPreference(analysis.getPreferredTime()))
                        .build())
                .requiresHuman(decision.getRequiresHuman())
                .shouldCreateLead(decision.getShouldCreateLead())
                .shouldNotifyHuman(decision.getRequiresHuman())
                .shouldBotReply(hasText(decision.getReply()))
                .reply(decision.getReply())
                .summaryForHuman(decision.getSummaryForHuman())
                .decisionReason("Decision generada por fallback rule-based.")
                .build();
    }

    private ContactPreference resolveContactPreference(String preferredTime) {
        if (preferredTime != null && preferredTime.toLowerCase().contains("asesora")) {
            return ContactPreference.HUMAN_CONTACT;
        }
        return null;
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}

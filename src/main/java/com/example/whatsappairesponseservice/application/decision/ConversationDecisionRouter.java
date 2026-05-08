package com.example.whatsappairesponseservice.application.decision;

import com.example.whatsappairesponseservice.config.BeautyBotProperties;
import com.example.whatsappairesponseservice.conversation.decision.ConversationContext;
import com.example.whatsappairesponseservice.conversation.decision.ConversationDecision;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConversationDecisionRouter {

    private final AiConversationDecisionService aiConversationDecisionService;
    private final RuleBasedConversationDecisionService ruleBasedConversationDecisionService;
    private final ConversationDecisionValidator decisionValidator;
    private final BeautyBotProperties properties;

    public ConversationDecision decide(ConversationContext context) {
        if (isAiDecisionEnabled()) {
            try {
                ConversationDecision aiDecision = aiConversationDecisionService.decide(context);
                return decisionValidator.validateAndFix(aiDecision, context);
            } catch (Exception e) {
                if (!isFallbackEnabled()) {
                    throw e;
                }
                log.warn("AI conversation decision failed. Falling back to rule-based flow. Cause: {}", e.getMessage());
            }
        }

        ConversationDecision fallbackDecision = ruleBasedConversationDecisionService.decide(context);
        return decisionValidator.validateAndFix(fallbackDecision, context);
    }

    private boolean isAiDecisionEnabled() {
        BeautyBotProperties.Ai.Decision decision = properties.getAi().getDecision();
        return properties.getAi().isEnabled() && decision != null && decision.isEnabled();
    }

    private boolean isFallbackEnabled() {
        BeautyBotProperties.Ai.Decision decision = properties.getAi().getDecision();
        return decision == null || decision.isFallbackEnabled();
    }

}

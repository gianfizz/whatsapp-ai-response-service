package com.example.whatsappairesponseservice.orchestrator;

import com.example.whatsappairesponseservice.enums.Intent;
import com.example.whatsappairesponseservice.enums.RequiredField;
import com.example.whatsappairesponseservice.model.BotDecision;
import com.example.whatsappairesponseservice.model.ConversationSession;
import com.example.whatsappairesponseservice.model.MessageAnalysis;
import com.example.whatsappairesponseservice.policy.HandoffPolicy;
import com.example.whatsappairesponseservice.resolver.MissingDataResolver;
import com.example.whatsappairesponseservice.response.BotResponseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ConversationOrchestrator {

    private final HandoffPolicy handoffPolicy;
    private final MissingDataResolver missingDataResolver;
    private final BotResponseService responseService;

    public BotDecision decide(ConversationSession session, MessageAnalysis analysis) {
        return decideWithContext(session, analysis).decision();
    }

    public OrchestrationResult decideWithContext(ConversationSession session, MessageAnalysis analysis) {
        if (handoffPolicy.shouldHandoffImmediately(analysis)) {
            enrichSessionWithAnalysis(session, analysis);
            BotDecision decision = responseService.handoffToHuman(session, analysis);
            return new OrchestrationResult(decision, null);
        }

        enrichSessionWithAnalysis(session, analysis);

        if (hasInformationalIntent(analysis) && !analysis.hasIntent(Intent.APPOINTMENT_REQUEST)) {
            BotDecision decision = responseService.answerInformational(analysis);
            return new OrchestrationResult(decision, null);
        }

        Optional<RequiredField> missingField = missingDataResolver.nextMissingField(session);
        if (missingField.isPresent()) {
            BotDecision decision = responseService.askFor(missingField.get(), session, analysis);
            return new OrchestrationResult(decision, missingField.get());
        }

        BotDecision decision = responseService.readyForHuman(session, analysis);
        return new OrchestrationResult(decision, null);
    }

    private boolean hasInformationalIntent(MessageAnalysis analysis) {
        return analysis.hasIntent(Intent.LOCATION_QUESTION)
                || analysis.hasIntent(Intent.OPENING_HOURS_QUESTION)
                || analysis.hasIntent(Intent.PRICE_QUESTION);
    }

    private void enrichSessionWithAnalysis(ConversationSession session, MessageAnalysis analysis) {
        if (notBlank(analysis.getTreatment())) {
            session.setTreatmentInterest(analysis.getTreatment());
        }
        if (notBlank(analysis.getExtractedName())) {
            session.setCustomerName(analysis.getExtractedName());
        }
        if (analysis.getFirstTime() != null) {
            session.setFirstTime(analysis.getFirstTime());
        }
        if (notBlank(analysis.getPreferredTime())) {
            session.setPreferredTime(analysis.getPreferredTime());
        }
    }

    private boolean notBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public record OrchestrationResult(BotDecision decision, RequiredField missingField) {
    }
}

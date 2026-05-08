package com.example.whatsappairesponseservice.conversation.orchestration;

import com.example.whatsappairesponseservice.conversation.state.Intent;
import com.example.whatsappairesponseservice.conversation.state.RequiredField;
import com.example.whatsappairesponseservice.conversation.model.BotDecision;
import com.example.whatsappairesponseservice.conversation.model.ConversationSession;
import com.example.whatsappairesponseservice.conversation.model.MessageAnalysis;
import com.example.whatsappairesponseservice.conversation.policy.HandoffPolicy;
import com.example.whatsappairesponseservice.conversation.resolver.MissingDataResolver;
import com.example.whatsappairesponseservice.conversation.reply.BotResponseService;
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
            session.setWaitingForField(null);
            BotDecision decision = responseService.handoffToHuman(session, analysis);
            return new OrchestrationResult(decision, null);
        }

        enrichSessionWithAnalysis(session, analysis);
        boolean hasInformationalIntent = hasInformationalIntent(analysis);
        boolean hasAppointmentIntent = analysis.hasIntent(Intent.APPOINTMENT_REQUEST);

        if (hasInformationalIntent && !hasAppointmentIntent) {
            BotDecision decision = responseService.answerInformational(analysis);
            return new OrchestrationResult(decision, null);
        }

        OrchestrationResult workflowResult = resolveCollectionWorkflow(session, analysis);
        if (hasInformationalIntent && hasAppointmentIntent) {
            BotDecision informationalDecision = responseService.answerInformational(analysis);
            BotDecision mergedDecision = withMergedReply(workflowResult.decision(), informationalDecision.getReply());
            return new OrchestrationResult(mergedDecision, workflowResult.missingField());
        }

        return workflowResult;
    }

    private OrchestrationResult resolveCollectionWorkflow(ConversationSession session, MessageAnalysis analysis) {
        Optional<RequiredField> missingField = missingDataResolver.nextMissingField(session);
        if (missingField.isPresent()) {
            session.setWaitingForField(missingField.get());
            BotDecision decision = responseService.askFor(missingField.get(), session, analysis);
            return new OrchestrationResult(decision, missingField.get());
        }

        session.setWaitingForField(null);
        BotDecision decision = responseService.readyForHuman(session, analysis);
        return new OrchestrationResult(decision, null);
    }

    private BotDecision withMergedReply(BotDecision decision, String informationalReply) {
        return BotDecision.builder()
                .reply(joinReplies(informationalReply, decision.getReply()))
                .nextState(decision.getNextState())
                .intent(decision.getIntent())
                .requiresHuman(decision.getRequiresHuman())
                .shouldCreateLead(decision.getShouldCreateLead())
                .summaryForHuman(decision.getSummaryForHuman())
                .build();
    }

    private String joinReplies(String first, String second) {
        if (!notBlank(first)) {
            return second;
        }
        if (!notBlank(second)) {
            return first;
        }
        return first.trim() + " " + second.trim();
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



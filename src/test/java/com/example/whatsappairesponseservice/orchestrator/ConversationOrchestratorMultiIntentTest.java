package com.example.whatsappairesponseservice.orchestrator;

import com.example.whatsappairesponseservice.config.BeautyBotProperties;
import com.example.whatsappairesponseservice.conversation.state.Intent;
import com.example.whatsappairesponseservice.conversation.model.BotDecision;
import com.example.whatsappairesponseservice.conversation.model.ConversationSession;
import com.example.whatsappairesponseservice.conversation.model.MessageAnalysis;
import com.example.whatsappairesponseservice.conversation.orchestration.ConversationOrchestrator;
import com.example.whatsappairesponseservice.conversation.policy.HandoffPolicy;
import com.example.whatsappairesponseservice.conversation.resolver.MissingDataResolver;
import com.example.whatsappairesponseservice.conversation.reply.BotResponseService;
import com.example.whatsappairesponseservice.conversation.state.ConversationState;
import com.example.whatsappairesponseservice.conversation.state.RequiredField;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ConversationOrchestratorMultiIntentTest {

    @Test
    void combinesGreetingLocationAndOpeningHoursInSingleReply() {
        BeautyBotProperties properties = new BeautyBotProperties();
        properties.setLocation("Av. Siempre Viva 742");
        properties.setOpeningHours("Lunes a viernes de 9 a 18 hs");

        ConversationOrchestrator orchestrator = new ConversationOrchestrator(
                new HandoffPolicy(),
                new MissingDataResolver(),
                new BotResponseService(properties)
        );

        ConversationSession session = ConversationSession.builder().phoneNumber("5491111111111").build();
        MessageAnalysis analysis = MessageAnalysis.builder()
                .intent(Intent.LOCATION_QUESTION)
                .intents(List.of(Intent.GREETING, Intent.OPENING_HOURS_QUESTION, Intent.LOCATION_QUESTION))
                .rawMessage("hola, donde estan y que horario tienen?")
                .build();

        BotDecision decision = orchestrator.decide(session, analysis);

        assertThat(decision.getReply()).contains("Hola");
        assertThat(decision.getReply()).contains("Av. Siempre Viva 742");
        assertThat(decision.getReply()).contains("Lunes a viernes de 9 a 18 hs");
        assertThat(decision.getRequiresHuman()).isFalse();
    }

    @Test
    void exposesMissingFieldInContextResult() {
        BeautyBotProperties properties = new BeautyBotProperties();
        ConversationOrchestrator orchestrator = new ConversationOrchestrator(
                new HandoffPolicy(),
                new MissingDataResolver(),
                new BotResponseService(properties)
        );

        ConversationSession session = ConversationSession.builder().phoneNumber("5491111111111").build();
        MessageAnalysis analysis = MessageAnalysis.builder()
                .intent(Intent.APPOINTMENT_REQUEST)
                .intents(List.of(Intent.GREETING, Intent.APPOINTMENT_REQUEST))
                .rawMessage("hola, quiero turno")
                .build();

        ConversationOrchestrator.OrchestrationResult result = orchestrator.decideWithContext(session, analysis);
        BotDecision decision = result.decision();

        assertThat(result.missingField()).isNotNull();
        assertThat(decision.getReply()).isNotBlank();
    }

    @Test
    void combinesInformationalAndDataCollectionWhenAppointmentIntentIsAlsoPresent() {
        BeautyBotProperties properties = new BeautyBotProperties();
        properties.setLocation("Av. Siempre Viva 742");

        ConversationOrchestrator orchestrator = new ConversationOrchestrator(
                new HandoffPolicy(),
                new MissingDataResolver(),
                new BotResponseService(properties)
        );

        ConversationSession session = ConversationSession.builder().phoneNumber("5491111111111").build();
        MessageAnalysis analysis = MessageAnalysis.builder()
                .intent(Intent.PRICE_QUESTION)
                .intents(List.of(Intent.GREETING, Intent.PRICE_QUESTION, Intent.APPOINTMENT_REQUEST))
                .treatment("Botox")
                .rawMessage("hola, cuanto sale botox y quiero turno")
                .build();

        ConversationOrchestrator.OrchestrationResult result = orchestrator.decideWithContext(session, analysis);
        BotDecision decision = result.decision();

        assertThat(result.missingField()).isEqualTo(RequiredField.FIRST_TIME);
        assertThat(session.getWaitingForField()).isEqualTo(RequiredField.FIRST_TIME);
        assertThat(decision.getNextState()).isEqualTo(ConversationState.COLLECTING_DATA);
        assertThat(decision.getReply().toLowerCase()).contains("evaluacion");
        assertThat(decision.getReply().toLowerCase()).contains("primera vez");
    }
}

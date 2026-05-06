package com.example.whatsappairesponseservice.orchestrator;

import com.example.whatsappairesponseservice.config.BeautyBotProperties;
import com.example.whatsappairesponseservice.enums.Intent;
import com.example.whatsappairesponseservice.model.BotDecision;
import com.example.whatsappairesponseservice.model.ConversationSession;
import com.example.whatsappairesponseservice.model.MessageAnalysis;
import com.example.whatsappairesponseservice.policy.HandoffPolicy;
import com.example.whatsappairesponseservice.resolver.MissingDataResolver;
import com.example.whatsappairesponseservice.response.BotResponseService;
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
}

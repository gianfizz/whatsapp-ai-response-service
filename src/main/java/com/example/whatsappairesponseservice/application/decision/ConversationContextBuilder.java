package com.example.whatsappairesponseservice.application.decision;

import com.example.whatsappairesponseservice.config.BeautyBotProperties;
import com.example.whatsappairesponseservice.conversation.decision.BotCapabilities;
import com.example.whatsappairesponseservice.conversation.decision.ClinicContext;
import com.example.whatsappairesponseservice.conversation.decision.ConversationContext;
import com.example.whatsappairesponseservice.conversation.decision.RecentConversationMessage;
import com.example.whatsappairesponseservice.conversation.model.ChatMessage;
import com.example.whatsappairesponseservice.conversation.model.ConversationMessage;
import com.example.whatsappairesponseservice.conversation.model.ConversationSession;
import com.example.whatsappairesponseservice.conversation.state.ConversationState;
import com.example.whatsappairesponseservice.conversation.state.Intent;
import com.example.whatsappairesponseservice.conversation.state.MessageDirection;
import com.example.whatsappairesponseservice.conversation.state.RequiredField;
import com.example.whatsappairesponseservice.conversation.service.ConversationMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ConversationContextBuilder {
    private static final int RECENT_MESSAGES_LIMIT = 8;
    private final BeautyBotProperties properties;
    private final ConversationMessageService conversationMessageService;

    public ConversationContext build(ConversationSession session, ChatMessage currentMessage) {
        List<RecentConversationMessage> recentMessages = conversationMessageService.findLatestBySessionId(
                        session.getId(),
                        RECENT_MESSAGES_LIMIT
                )
                .stream()
                .map(this::toRecentMessage)
                .toList();

        return ConversationContext.builder()
                .clinic(buildClinicContext())
                .botCapabilities(buildBotCapabilities())
                .currentSession(session)
                .currentMessage(currentMessage)
                .lastBotMessage(findLastBotMessage(recentMessages))
                .recentMessages(recentMessages)
                .allowedStates(allowedStates())
                .allowedIntents(Arrays.asList(Intent.values()))
                .requiredLeadFields(List.of("treatmentInterest", "customerName", "firstTime", "preferredTime or contactPreference"))
                .mandatoryRules(mandatoryRules())
                .allowedWaitingFields(Arrays.asList(RequiredField.values()))
                .build();
    }

    private ClinicContext buildClinicContext() {
        return ClinicContext.builder()
                .name(properties.getClinicName())
                .location(properties.getLocation())
                .openingHours(properties.getOpeningHours())
                .pricePolicy("Los precios pueden depender de la evaluacion profesional, tratamiento, zona y cantidad de sesiones.")
                .treatmentPolicy("El bot puede dar informacion general, pero no debe diagnosticar ni recomendar tratamientos medicos personalizados.")
                .build();
    }

    private BotCapabilities buildBotCapabilities() {
        BeautyBotProperties.BotCapabilitiesConfig capabilities = resolveBotCapabilities();
        return BotCapabilities.builder()
                .canCollectLeadData(capabilities.isCanCollectLeadData())
                .canNotifyHuman(capabilities.isCanNotifyHuman())
                .canConfirmAppointment(capabilities.isCanConfirmAppointment())
                .canCheckAvailability(capabilities.isCanCheckAvailability())
                .canGiveExactPrices(capabilities.isCanGiveExactPrices())
                .canProvideMedicalAdvice(capabilities.isCanProvideMedicalAdvice())
                .canCancelAppointments(capabilities.isCanCancelAppointments())
                .canRescheduleAppointments(capabilities.isCanRescheduleAppointments())
                .build();
    }

    private BeautyBotProperties.BotCapabilitiesConfig resolveBotCapabilities() {
        BeautyBotProperties.BotCapabilitiesConfig capabilities = properties.getBotCapabilities();
        return capabilities != null ? capabilities : new BeautyBotProperties.BotCapabilitiesConfig();
    }

    private RecentConversationMessage toRecentMessage(ConversationMessage message) {
        return RecentConversationMessage.builder()
                .direction(message.getDirection())
                .content(message.getContent())
                .build();
    }

    private String findLastBotMessage(List<RecentConversationMessage> messages) {
        for (int i = messages.size() - 1; i >= 0; i--) {
            RecentConversationMessage message = messages.get(i);
            if (message.getDirection() == MessageDirection.OUTBOUND) {
                return message.getContent();
            }
        }
        return null;
    }

    private Map<ConversationState, String> allowedStates() {
        Map<ConversationState, String> states = new LinkedHashMap<>();
        states.put(ConversationState.COLLECTING_DATA, "El bot esta recolectando datos minimos del cliente antes de pasar la conversacion a una asesora.");
        states.put(ConversationState.READY_FOR_HUMAN, "Ya hay datos suficientes para que una asesora continue. El bot puede enviar un mensaje breve de cierre y luego debe dejar de responder.");
        states.put(ConversationState.HUMAN_HANDOFF, "El usuario pidio una persona, hizo una queja, realizo una consulta medica delicada, quiere cancelar/reprogramar, o el caso requiere intervencion humana. El bot puede enviar un mensaje breve de derivacion y luego debe dejar de responder.");
        states.put(ConversationState.CLOSED, "Conversacion cerrada. No debe continuar el flujo.");
        return states;
    }

    private List<String> mandatoryRules() { // TODO revisar esto
        return List.of(
                "Return only valid JSON. Do not use markdown.",
                "Use Spanish with a serious, professional, human, administrative tone.",
                "Do not use emojis.",
                "Do not use exclamation marks.",
                "Do not use opening inverted question marks.",
                "Do not invent customer data.",
                "Extract only data clearly stated by the customer or clearly implied by the conversation.",
                "Do not overwrite existing session data with null.",
                "Do not ask again for information already present in currentSession.",
                "Ask for only one missing field at a time.",
                "If the customer answers the question that was asked in lastBotMessage, interpret the answer using that context.",
                "If currentSession.waitingForField is not null, prioritize interpreting the current message as an answer to that field.",
                "If the customer chooses to be contacted by a human or says they will wait to be contacted, set contactPreference to HUMAN_CONTACT and consider the preferred time/contact preference resolved.",
                "If all requiredLeadFields are complete, set nextState to READY_FOR_HUMAN.",
                "If nextState is READY_FOR_HUMAN, shouldCreateLead must be true and requiresHuman must be true.",
                "If nextState is READY_FOR_HUMAN, write a short closing reply telling the customer their request was registered and a human will contact them.",
                "If the customer explicitly asks to speak with a human, set nextState to HUMAN_HANDOFF.",
                "If the customer complains, is angry, or reports a problem with service, set nextState to HUMAN_HANDOFF.",
                "If the customer asks for medical advice, diagnosis, risks, contraindications, side effects, pregnancy compatibility, medication compatibility, or whether a treatment is suitable for them personally, set nextState to HUMAN_HANDOFF.",
                "If the customer wants to cancel or reschedule an existing appointment, set nextState to HUMAN_HANDOFF.",
                "If nextState is HUMAN_HANDOFF, requiresHuman must be true and shouldNotifyHuman must be true.",
                "If nextState is HUMAN_HANDOFF, write a short reply telling the customer that a human will continue the conversation.",
                "If the bot does not have calendar access, do not confirm appointments, dates, times, or availability.",
                "If the bot does not have price access, do not provide exact prices. Explain briefly that values depend on evaluation or details and offer to pass the request to a human.",
                "Do not provide medical advice. For medical questions, route to a human.",
                "If the customer only greets and no useful data is known, ask what treatment or consultation they are interested in.",
                "If the customer asks location or opening hours, answer using clinic data.",
                "If the customer asks price and also seems interested in booking or being contacted, answer the price policy briefly and continue collecting lead data.",
                "If the customer message contains multiple intents, handle the informational part briefly and continue the lead flow.",
                "If the customer thanks the bot while the conversation is still collecting data, continue with the next missing field only if appropriate.",
                "If the current state is READY_FOR_HUMAN or HUMAN_HANDOFF, nextState must remain the same and shouldBotReply should usually be false.",
                "The reply field must contain the exact text that should be sent to the customer when shouldBotReply is true.",
                "If shouldBotReply is false, reply must be null."
        );
    }

}

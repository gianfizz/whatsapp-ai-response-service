package com.example.whatsappairesponseservice.application.usecase;

import com.example.whatsappairesponseservice.application.ChatService;
import com.example.whatsappairesponseservice.application.decision.ConversationContextBuilder;
import com.example.whatsappairesponseservice.application.decision.ConversationDecisionRouter;
import com.example.whatsappairesponseservice.application.decision.ConversationDecisionValidator;
import com.example.whatsappairesponseservice.application.support.ChatMessageValidator;
import com.example.whatsappairesponseservice.application.support.ConversationMessageHistoryService;
import com.example.whatsappairesponseservice.application.support.HumanHandoffService;
import com.example.whatsappairesponseservice.application.support.InboundMessageNormalizer;
import com.example.whatsappairesponseservice.conversation.decision.ConversationContext;
import com.example.whatsappairesponseservice.conversation.decision.ConversationDecision;
import com.example.whatsappairesponseservice.conversation.model.BotDecision;
import com.example.whatsappairesponseservice.conversation.model.ChatMessage;
import com.example.whatsappairesponseservice.conversation.model.ChatResult;
import com.example.whatsappairesponseservice.conversation.model.ConversationSession;
import com.example.whatsappairesponseservice.conversation.service.ConversationService;
import com.example.whatsappairesponseservice.conversation.state.ConversationState;
import com.example.whatsappairesponseservice.lead.service.LeadService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class HandleIncomingMessageUseCase implements ChatService {
    private final ConversationService conversationService;
    private final ConversationMessageHistoryService messageHistoryService;
    private final LeadService leadService;
    private final HumanHandoffService humanHandoffService;
    private final InboundMessageNormalizer inboundMessageNormalizer;
    private final ChatMessageValidator chatMessageValidator;
    private final ConversationContextBuilder conversationContextBuilder;
    private final ConversationDecisionRouter conversationDecisionRouter;
    private final ConversationDecisionValidator conversationDecisionValidator;

    @Override
    @Transactional
    public ChatResult handleMessage(ChatMessage request) {
        ChatMessage normalizedRequest = inboundMessageNormalizer.normalize(request);
        chatMessageValidator.validateNormalized(normalizedRequest);

        if (messageHistoryService.isInboundAlreadyProcessed(normalizedRequest)) {
            return ChatResult.builder()
                    .reply(null)
                    .requiresHuman(false)
                    .build();
        }

        ConversationSession session = conversationService.getOrCreate(normalizedRequest.getPhoneNumber());

        if (!messageHistoryService.saveInbound(session, normalizedRequest)) {
            return ChatResult.builder()
                    .reply(null)
                    .state(session.getState())
                    .requiresHuman(Boolean.TRUE.equals(session.getRequiresHuman()))
                    .build();
        }

        if (humanHandoffService.isWaitingForHuman(session)) {
            conversationService.markCustomerMessageNow(session);
            humanHandoffService.notifyAdvisorAboutNewCustomerMessage(session, normalizedRequest.getMessage());
            return ChatResult.builder()
                    .reply(null)
                    .state(session.getState())
                    .requiresHuman(true)
                    .build();
        }

        ConversationDecision decision = processConversation(normalizedRequest, session);

        if (Boolean.TRUE.equals(decision.getShouldBotReply()) && hasText(decision.getReply())) {
            messageHistoryService.saveOutbound(session, decision.getReply());
        }

        if (Boolean.TRUE.equals(decision.getShouldCreateLead())) {
            leadService.createOrUpdateFromSession(session);
        }

        return ChatResult.builder()
                .reply(Boolean.TRUE.equals(decision.getShouldBotReply()) ? decision.getReply() : null)
                .state(decision.getNextState())
                .requiresHuman(decision.getRequiresHuman())
                .build();
    }

    private ConversationDecision processConversation(ChatMessage request, ConversationSession session) {
        ConversationState previousState = session.getState();
        ConversationContext context = conversationContextBuilder.build(session, request);
        ConversationDecision decision = conversationDecisionRouter.decide(context);

        conversationDecisionValidator.applyExtractedDataToSession(session, decision);
        BotDecision botDecision = decision.toBotDecision();
        conversationService.applyDecision(session, botDecision);
        humanHandoffService.notifyAdvisorIfTransitioned(previousState, botDecision, session);
        return decision;
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

}

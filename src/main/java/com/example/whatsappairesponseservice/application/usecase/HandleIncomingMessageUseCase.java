package com.example.whatsappairesponseservice.application.usecase;

import com.example.whatsappairesponseservice.application.ChatService;
import com.example.whatsappairesponseservice.application.support.ChatMessageValidator;
import com.example.whatsappairesponseservice.application.support.ConversationEngine;
import com.example.whatsappairesponseservice.application.support.ConversationMessageHistoryService;
import com.example.whatsappairesponseservice.application.support.HumanHandoffService;
import com.example.whatsappairesponseservice.application.support.InboundMessageNormalizer;
import com.example.whatsappairesponseservice.application.support.ReplyGenerator;
import com.example.whatsappairesponseservice.conversation.model.BotDecision;
import com.example.whatsappairesponseservice.conversation.model.ChatMessage;
import com.example.whatsappairesponseservice.conversation.model.ChatResult;
import com.example.whatsappairesponseservice.conversation.model.ConversationSession;
import com.example.whatsappairesponseservice.conversation.service.ConversationService;
import com.example.whatsappairesponseservice.lead.service.LeadService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HandleIncomingMessageUseCase implements ChatService {

    private final ConversationService conversationService;
    private final ConversationMessageHistoryService messageHistoryService;
    private final ConversationEngine conversationEngine;
    private final ReplyGenerator replyGenerator;
    private final LeadService leadService;
    private final HumanHandoffService humanHandoffService;
    private final InboundMessageNormalizer inboundMessageNormalizer;
    private final ChatMessageValidator chatMessageValidator;

    @Override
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

        BotDecision finalDecision = processConversation(normalizedRequest, session);

        messageHistoryService.saveOutbound(session, finalDecision.getReply());

        if (Boolean.TRUE.equals(finalDecision.getShouldCreateLead())) {
            leadService.createOrUpdateFromSession(session);
        }

        return ChatResult.builder()
                .reply(finalDecision.getReply())
                .state(finalDecision.getNextState())
                .requiresHuman(finalDecision.getRequiresHuman())
                .build();
    }

    private BotDecision processConversation(ChatMessage request, ConversationSession session) {
        var previousState = session.getState();
        ConversationEngine.EngineResult engineResult = conversationEngine.analyzeDecideAndApply(session, request.getMessage());
        BotDecision finalDecision = replyGenerator.generate(session, engineResult);
        humanHandoffService.notifyAdvisorIfTransitioned(previousState, finalDecision, session);
        return finalDecision;
    }
}

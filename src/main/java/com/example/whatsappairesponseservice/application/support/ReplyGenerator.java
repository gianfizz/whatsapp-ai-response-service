package com.example.whatsappairesponseservice.application.support;

import com.example.whatsappairesponseservice.ai.openai.OpenAiReplyService;
import com.example.whatsappairesponseservice.application.support.ConversationEngine.EngineResult;
import com.example.whatsappairesponseservice.conversation.model.BotDecision;
import com.example.whatsappairesponseservice.conversation.model.ConversationSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReplyGenerator {

    private final OpenAiReplyService openAiReplyService;

    public BotDecision generate(ConversationSession session, EngineResult engineResult) {
        BotDecision decision = engineResult.decision();
        return openAiReplyService.buildReply(
                        session,
                        engineResult.analysis(),
                        decision,
                        engineResult.missingField()
                )
                .map(reply -> withReply(decision, reply))
                .orElse(decision);
    }

    private BotDecision withReply(BotDecision decision, String reply) {
        return BotDecision.builder()
                .reply(reply)
                .nextState(decision.getNextState())
                .intent(decision.getIntent())
                .requiresHuman(decision.getRequiresHuman())
                .shouldCreateLead(decision.getShouldCreateLead())
                .summaryForHuman(decision.getSummaryForHuman())
                .build();
    }
}

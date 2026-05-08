package com.example.whatsappairesponseservice.conversation.decision;

import com.example.whatsappairesponseservice.conversation.state.MessageDirection;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RecentConversationMessage {
    private MessageDirection direction;
    private String content;
}

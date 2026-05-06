package com.example.whatsappairesponseservice.model;

import com.example.whatsappairesponseservice.enums.MessageDirection;
import com.example.whatsappairesponseservice.enums.SenderType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ConversationMessage {

    private Long id;
    private Long sessionId;
    private String phoneNumber;
    private MessageDirection direction;
    private SenderType senderType;
    private String content;
    private LocalDateTime createdAt;
}

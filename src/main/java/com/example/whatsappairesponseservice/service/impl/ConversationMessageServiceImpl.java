package com.example.whatsappairesponseservice.service.impl;

import com.example.whatsappairesponseservice.enums.MessageDirection;
import com.example.whatsappairesponseservice.enums.SenderType;
import com.example.whatsappairesponseservice.model.ConversationMessage;
import com.example.whatsappairesponseservice.model.ConversationSession;
import com.example.whatsappairesponseservice.repository.ConversationMessageModelRepository;
import com.example.whatsappairesponseservice.service.ConversationMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ConversationMessageServiceImpl implements ConversationMessageService {

    private final ConversationMessageModelRepository repository;

    @Override
    public void saveInbound(ConversationSession session, String content) {
        save(session, content, MessageDirection.INBOUND, SenderType.CUSTOMER);
    }

    @Override
    public void saveOutbound(ConversationSession session, String content) {
        save(session, content, MessageDirection.OUTBOUND, SenderType.BOT);
    }

    private void save(ConversationSession session, String content, MessageDirection direction, SenderType senderType) {
        repository.save(ConversationMessage.builder()
                .sessionId(session.getId())
                .phoneNumber(session.getPhoneNumber())
                .direction(direction)
                .senderType(senderType)
                .content(content)
                .createdAt(LocalDateTime.now())
                .build());
    }
}

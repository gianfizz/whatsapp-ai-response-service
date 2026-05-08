package com.example.whatsappairesponseservice.conversation.service.impl;

import com.example.whatsappairesponseservice.config.BeautyBotProperties;
import com.example.whatsappairesponseservice.conversation.model.ConversationSession;
import com.example.whatsappairesponseservice.persistence.repository.ConversationSessionModelRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConversationServiceImplTest {

    @Mock
    private ConversationSessionModelRepository repository;

    @Mock
    private BeautyBotProperties properties;

    @InjectMocks
    private ConversationServiceImpl service;

    @Test
    void usesStateSpecificWindowsWhenConfigured() {
        String phoneNumber = "5491112345678";
        BeautyBotProperties.Conversation conversation = new BeautyBotProperties.Conversation();
        conversation.setCollectingReuseHours(24);
        conversation.setReadyForHumanReuseHours(168);
        conversation.setHumanHandoffReuseHours(168);

        ConversationSession reusable = ConversationSession.builder().id(1L).phoneNumber(phoneNumber).build();
        when(properties.getConversation()).thenReturn(conversation);
        when(properties.getConversationSessionReuseHours()).thenReturn(null);
        when(repository.findLatestReusableByPhoneNumber(eq(phoneNumber), any(), any(), any()))
                .thenReturn(Optional.of(reusable));

        ConversationSession result = service.getOrCreate(phoneNumber);

        ArgumentCaptor<LocalDateTime> collectingAfterCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<LocalDateTime> readyForHumanAfterCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<LocalDateTime> humanHandoffAfterCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(repository).findLatestReusableByPhoneNumber(
                eq(phoneNumber),
                collectingAfterCaptor.capture(),
                readyForHumanAfterCaptor.capture(),
                humanHandoffAfterCaptor.capture()
        );

        LocalDateTime collectingAfter = collectingAfterCaptor.getValue();
        LocalDateTime readyForHumanAfter = readyForHumanAfterCaptor.getValue();
        LocalDateTime humanHandoffAfter = humanHandoffAfterCaptor.getValue();

        assertThat(result).isSameAs(reusable);
        assertThat(Duration.between(readyForHumanAfter, collectingAfter).toHours()).isBetween(143L, 145L);
        assertThat(Math.abs(ChronoUnit.SECONDS.between(readyForHumanAfter, humanHandoffAfter))).isLessThanOrEqualTo(1L);
    }

    @Test
    void fallsBackToLegacyWindowWhenStateSpecificValuesAreMissing() {
        String phoneNumber = "5491112345678";
        BeautyBotProperties.Conversation conversation = new BeautyBotProperties.Conversation();

        when(properties.getConversation()).thenReturn(conversation);
        when(properties.getConversationSessionReuseHours()).thenReturn(48);
        when(repository.findLatestReusableByPhoneNumber(eq(phoneNumber), any(), any(), any()))
                .thenReturn(Optional.of(ConversationSession.builder().id(2L).phoneNumber(phoneNumber).build()));

        service.getOrCreate(phoneNumber);

        ArgumentCaptor<LocalDateTime> collectingAfterCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<LocalDateTime> readyForHumanAfterCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<LocalDateTime> humanHandoffAfterCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(repository).findLatestReusableByPhoneNumber(
                eq(phoneNumber),
                collectingAfterCaptor.capture(),
                readyForHumanAfterCaptor.capture(),
                humanHandoffAfterCaptor.capture()
        );

        LocalDateTime collectingAfter = collectingAfterCaptor.getValue();
        LocalDateTime readyForHumanAfter = readyForHumanAfterCaptor.getValue();
        LocalDateTime humanHandoffAfter = humanHandoffAfterCaptor.getValue();

        assertThat(Math.abs(ChronoUnit.SECONDS.between(collectingAfter, readyForHumanAfter))).isLessThanOrEqualTo(1L);
        assertThat(Math.abs(ChronoUnit.SECONDS.between(readyForHumanAfter, humanHandoffAfter))).isLessThanOrEqualTo(1L);
    }

    @Test
    void usesDefaultWindowsWhenNothingIsConfigured() {
        String phoneNumber = "5491112345678";
        BeautyBotProperties.Conversation conversation = new BeautyBotProperties.Conversation();

        when(properties.getConversation()).thenReturn(conversation);
        when(properties.getConversationSessionReuseHours()).thenReturn(null);
        when(repository.findLatestReusableByPhoneNumber(eq(phoneNumber), any(), any(), any()))
                .thenReturn(Optional.of(ConversationSession.builder().id(3L).phoneNumber(phoneNumber).build()));

        service.getOrCreate(phoneNumber);

        ArgumentCaptor<LocalDateTime> collectingAfterCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<LocalDateTime> readyForHumanAfterCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<LocalDateTime> humanHandoffAfterCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(repository).findLatestReusableByPhoneNumber(
                eq(phoneNumber),
                collectingAfterCaptor.capture(),
                readyForHumanAfterCaptor.capture(),
                humanHandoffAfterCaptor.capture()
        );

        LocalDateTime collectingAfter = collectingAfterCaptor.getValue();
        LocalDateTime readyForHumanAfter = readyForHumanAfterCaptor.getValue();
        LocalDateTime humanHandoffAfter = humanHandoffAfterCaptor.getValue();

        assertThat(Duration.between(readyForHumanAfter, collectingAfter).toHours()).isBetween(143L, 145L);
        assertThat(Math.abs(ChronoUnit.SECONDS.between(readyForHumanAfter, humanHandoffAfter))).isLessThanOrEqualTo(1L);
    }
}

package com.example.whatsappairesponseservice.ai;

import com.example.whatsappairesponseservice.conversation.state.Intent;
import com.example.whatsappairesponseservice.conversation.state.RequiredField;
import com.example.whatsappairesponseservice.conversation.model.ConversationSession;
import com.example.whatsappairesponseservice.conversation.model.MessageAnalysis;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RuleBasedMessageAnalyzerTest {

    private final RuleBasedMessageAnalyzer analyzer = new RuleBasedMessageAnalyzer();

    @Test
    void detectsMultipleIntentsInOneMessage() {
        ConversationSession session = ConversationSession.builder().build();

        MessageAnalysis analysis = analyzer.analyze("Hola, me pasas ubicacion y horarios?", session);

        assertThat(analysis.getIntents())
                .contains(Intent.GREETING, Intent.LOCATION_QUESTION, Intent.OPENING_HOURS_QUESTION);
        assertThat(analysis.getIntent()).isEqualTo(Intent.LOCATION_QUESTION);
    }

    @Test
    void doesNotAssumeFirstTimeFromGenericYesWhenNotWaitingForThatField() {
        ConversationSession session = ConversationSession.builder().build();

        MessageAnalysis analysis = analyzer.analyze("si, quiero saber el precio", session);

        assertThat(analysis.getFirstTime()).isNull();
        assertThat(analysis.getIntents()).contains(Intent.PRICE_QUESTION);
    }

    @Test
    void resolvesFirstTimeFromYesWhenSessionIsWaitingForFirstTime() {
        ConversationSession session = ConversationSession.builder()
                .waitingForField(RequiredField.FIRST_TIME)
                .build();

        MessageAnalysis analysis = analyzer.analyze("si", session);

        assertThat(analysis.getFirstTime()).isTrue();
    }

    @Test
    void doesNotCapturePlainNumbersAsPreferredTimeWhenNotWaitingForTime() {
        ConversationSession session = ConversationSession.builder().build();

        MessageAnalysis analysis = analyzer.analyze("quiero 2 zonas", session);

        assertThat(analysis.getPreferredTime()).isNull();
    }

    @Test
    void extractsNameConservativelyFromSelfIdentificationWithAdditionalIntent() {
        ConversationSession session = ConversationSession.builder().build();

        MessageAnalysis analysis = analyzer.analyze("Soy Gian y quiero botox", session);

        assertThat(analysis.getExtractedName()).isEqualTo("Gian");
        assertThat(analysis.getTreatment()).isEqualTo("Botox");
    }

    @Test
    void trimsTrailingContextWhenWaitingForName() {
        ConversationSession session = ConversationSession.builder()
                .waitingForField(RequiredField.NAME)
                .build();

        MessageAnalysis analysis = analyzer.analyze("Gian y quiero botox", session);

        assertThat(analysis.getExtractedName()).isEqualTo("Gian");
    }
}

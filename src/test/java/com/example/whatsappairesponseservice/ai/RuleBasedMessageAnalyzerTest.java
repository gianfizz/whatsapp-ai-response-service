package com.example.whatsappairesponseservice.ai;

import com.example.whatsappairesponseservice.enums.Intent;
import com.example.whatsappairesponseservice.model.ConversationSession;
import com.example.whatsappairesponseservice.model.MessageAnalysis;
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
}

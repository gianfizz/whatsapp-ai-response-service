package com.example.whatsappairesponseservice.model;

import com.example.whatsappairesponseservice.enums.ConversationState;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ConversationSession {

    private Long id;
    private String phoneNumber;
    private ConversationState state;
    private String customerName;
    private String treatmentInterest;
    private Boolean firstTime;
    private String preferredTime;
    private Boolean requiresHuman;
    private String summaryForHuman;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

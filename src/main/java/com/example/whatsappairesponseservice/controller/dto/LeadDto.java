package com.example.whatsappairesponseservice.controller.dto;

import com.example.whatsappairesponseservice.lead.state.LeadStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeadDto {

    private Long id;
    private Long sessionId;
    private String phoneNumber;
    private String customerName;
    private String treatmentInterest;
    private Boolean firstTime;
    private String preferredTime;
    private LeadStatus status;
    private String summary;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}



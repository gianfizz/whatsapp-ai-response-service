package com.example.whatsappairesponseservice.lead.service.impl;

import com.example.whatsappairesponseservice.lead.state.LeadStatus;
import com.example.whatsappairesponseservice.conversation.model.ConversationSession;
import com.example.whatsappairesponseservice.lead.model.Lead;
import com.example.whatsappairesponseservice.persistence.repository.LeadModelRepository;
import com.example.whatsappairesponseservice.lead.service.LeadService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeadServiceImpl implements LeadService {

    private final LeadModelRepository repository;

    @Override
    public Lead createOrUpdateFromSession(ConversationSession session) {
        LocalDateTime now = LocalDateTime.now();
        Lead lead = repository.findBySessionId(session.getId())
                .orElseGet(() -> Lead.builder()
                        .sessionId(session.getId())
                        .phoneNumber(session.getPhoneNumber())
                        .createdAt(now)
                        .build());

        lead.setSessionId(session.getId());
        lead.setCustomerName(session.getCustomerName());
        lead.setTreatmentInterest(session.getTreatmentInterest());
        lead.setFirstTime(session.getFirstTime());
        lead.setPreferredTime(session.getPreferredTime());
        lead.setStatus(LeadStatus.WAITING_FOR_HUMAN);
        lead.setSummary(session.getSummaryForHuman());
        lead.setUpdatedAt(now);

        return repository.save(lead);
    }

    @Override
    public List<Lead> findAll() {
        return repository.findAll();
    }
}



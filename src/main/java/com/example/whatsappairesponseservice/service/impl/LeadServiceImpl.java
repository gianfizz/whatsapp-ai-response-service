package com.example.whatsappairesponseservice.service.impl;

import com.example.whatsappairesponseservice.enums.LeadStatus;
import com.example.whatsappairesponseservice.model.ConversationSession;
import com.example.whatsappairesponseservice.model.Lead;
import com.example.whatsappairesponseservice.repository.LeadModelRepository;
import com.example.whatsappairesponseservice.service.LeadService;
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

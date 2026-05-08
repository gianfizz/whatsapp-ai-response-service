package com.example.whatsappairesponseservice.lead.service;

import com.example.whatsappairesponseservice.conversation.model.ConversationSession;
import com.example.whatsappairesponseservice.lead.model.Lead;

import java.util.List;

public interface LeadService {

    Lead createOrUpdateFromSession(ConversationSession session);

    List<Lead> findAll();
}



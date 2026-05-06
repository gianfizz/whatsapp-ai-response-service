package com.example.whatsappairesponseservice.service;

import com.example.whatsappairesponseservice.model.ConversationSession;
import com.example.whatsappairesponseservice.model.Lead;

import java.util.List;

public interface LeadService {

    Lead createOrUpdateFromSession(ConversationSession session);

    List<Lead> findAll();
}

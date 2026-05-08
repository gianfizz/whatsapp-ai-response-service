package com.example.whatsappairesponseservice.persistence.repository;

import com.example.whatsappairesponseservice.persistence.dao.LeadDao;
import com.example.whatsappairesponseservice.persistence.mapper.LeadEntityMapper;
import com.example.whatsappairesponseservice.lead.model.Lead;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class LeadModelRepository {

    private final LeadDao dao;
    private final LeadEntityMapper mapper;

    public Optional<Lead> findBySessionId(Long sessionId) {
        return dao.findBySessionId(sessionId).map(mapper::toModel);
    }

    public Lead save(Lead lead) {
        return mapper.toModel(dao.save(mapper.toEntity(lead)));
    }

    public List<Lead> findAll() {
        return mapper.toModels(dao.findAll());
    }
}



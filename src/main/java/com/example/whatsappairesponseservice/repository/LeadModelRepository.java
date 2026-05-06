package com.example.whatsappairesponseservice.repository;

import com.example.whatsappairesponseservice.dao.LeadDao;
import com.example.whatsappairesponseservice.mapper.LeadEntityMapper;
import com.example.whatsappairesponseservice.model.Lead;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class LeadModelRepository {

    private final LeadDao dao;
    private final LeadEntityMapper mapper;

    public Optional<Lead> findLatestByPhoneNumber(String phoneNumber) {
        return dao.findTopByPhoneNumberOrderByUpdatedAtDesc(phoneNumber).map(mapper::toModel);
    }

    public Lead save(Lead lead) {
        return mapper.toModel(dao.save(mapper.toEntity(lead)));
    }

    public List<Lead> findAll() {
        return mapper.toModels(dao.findAll());
    }
}


package com.example.whatsappairesponseservice.persistence.dao;

import com.example.whatsappairesponseservice.persistence.entity.LeadEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LeadDao extends JpaRepository<LeadEntity, Long> {

    Optional<LeadEntity> findBySessionId(Long sessionId);
}



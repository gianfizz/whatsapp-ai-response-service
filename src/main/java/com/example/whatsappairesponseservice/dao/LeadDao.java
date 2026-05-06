package com.example.whatsappairesponseservice.dao;

import com.example.whatsappairesponseservice.entity.LeadEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LeadDao extends JpaRepository<LeadEntity, Long> {

    Optional<LeadEntity> findTopByPhoneNumberOrderByUpdatedAtDesc(String phoneNumber);
}


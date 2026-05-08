package com.example.whatsappairesponseservice.persistence.mapper;

import com.example.whatsappairesponseservice.persistence.entity.LeadEntity;
import com.example.whatsappairesponseservice.lead.model.Lead;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface LeadEntityMapper {

    Lead toModel(LeadEntity entity);

    @Mapping(target = "session", ignore = true)
    LeadEntity toEntity(Lead model);

    List<Lead> toModels(List<LeadEntity> entities);
}



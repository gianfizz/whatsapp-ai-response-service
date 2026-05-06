package com.example.whatsappairesponseservice.mapper;

import com.example.whatsappairesponseservice.entity.LeadEntity;
import com.example.whatsappairesponseservice.model.Lead;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface LeadEntityMapper {

    Lead toModel(LeadEntity entity);

    LeadEntity toEntity(Lead model);

    List<Lead> toModels(List<LeadEntity> entities);
}


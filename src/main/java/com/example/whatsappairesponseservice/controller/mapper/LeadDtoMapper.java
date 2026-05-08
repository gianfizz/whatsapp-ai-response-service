package com.example.whatsappairesponseservice.controller.mapper;

import com.example.whatsappairesponseservice.controller.dto.LeadDto;
import com.example.whatsappairesponseservice.lead.model.Lead;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface LeadDtoMapper {

    LeadDto toDto(Lead model);

    List<LeadDto> toDtos(List<Lead> models);
}




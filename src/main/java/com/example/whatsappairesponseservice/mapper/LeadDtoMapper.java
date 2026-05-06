package com.example.whatsappairesponseservice.mapper;

import com.example.whatsappairesponseservice.dto.LeadDto;
import com.example.whatsappairesponseservice.model.Lead;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface LeadDtoMapper {

    LeadDto toDto(Lead model);

    List<LeadDto> toDtos(List<Lead> models);
}


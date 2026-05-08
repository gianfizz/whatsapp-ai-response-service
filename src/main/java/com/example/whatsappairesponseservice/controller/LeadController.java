package com.example.whatsappairesponseservice.controller;

import com.example.whatsappairesponseservice.controller.dto.LeadDto;
import com.example.whatsappairesponseservice.controller.mapper.LeadDtoMapper;
import com.example.whatsappairesponseservice.lead.service.LeadService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/leads")
public class LeadController {

    private final LeadService leadService;
    private final LeadDtoMapper leadDtoMapper;

    @GetMapping
    public List<LeadDto> findAll() {
        return leadDtoMapper.toDtos(leadService.findAll());
    }
}



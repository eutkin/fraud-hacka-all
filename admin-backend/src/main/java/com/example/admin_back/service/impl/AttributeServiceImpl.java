package com.example.admin_back.service.impl;

import com.example.admin_back.dto.AttributeDto;
import com.example.admin_back.entity.AttributeEntity;
import com.example.admin_back.mapper.AttributeMapper;
import com.example.admin_back.repository.AttributeRepository;
import com.example.admin_back.service.AttributeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AttributeServiceImpl implements AttributeService {

    private final AttributeRepository attributeRepository;
    private final AttributeMapper attributeMapper;

    @Override
    public List<AttributeDto> getAttributes(Boolean corr) {
        List<AttributeEntity> entities;
        if (corr != null && corr) {
            entities = attributeRepository.findByCorrTrue();
        } else {
            entities = attributeRepository.findAll();
        }
        return attributeMapper.toDtoList(entities);
    }
}
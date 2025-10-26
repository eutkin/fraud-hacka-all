package com.example.admin_back.service;

import com.example.admin_back.dto.AttributeDto;

import java.util.List;

public interface AttributeService {
    List<AttributeDto> getAttributes(Boolean corr);
}

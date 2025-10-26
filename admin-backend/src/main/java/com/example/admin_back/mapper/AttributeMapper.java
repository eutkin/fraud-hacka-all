package com.example.admin_back.mapper;

import com.example.admin_back.dto.AttributeDto;
import com.example.admin_back.entity.AttributeEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AttributeMapper {

    AttributeMapper INSTANCE = Mappers.getMapper(AttributeMapper.class);

    AttributeDto toDto(AttributeEntity entity);

    AttributeEntity toEntity(AttributeDto dto);

    List<AttributeDto> toDtoList(List<AttributeEntity> entities);

    List<AttributeEntity> toEntityList(List<AttributeDto> dtos);
}
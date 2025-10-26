package com.example.admin_back.mapper;

import com.example.admin_back.dto.*;
import com.example.admin_back.entity.CorrelationEntity;
import com.example.admin_back.entity.CorrelationFunctionEntity;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", uses = {ConditionMapper.class})
public abstract class CorrelationMapper {

    @Mapping(target = "historyFilter", source = "historyFilter")
    public abstract CorrelationDto toDto(CorrelationEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "calculationFunction", expression = "java(dto.getCalculationFunction().name())")
    @Mapping(target = "historyFilter", source = "historyFilter")
    public abstract CorrelationEntity toEntity(CorrelationCreateDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "corrAttribute", ignore = true)
    @Mapping(target = "calculationFunction", expression = "java(dto.getCalculationFunction().name())")
    @Mapping(target = "historyFilter", source = "historyFilter")
    public abstract void updateEntityFromDto(CorrelationUpdateDto dto, @MappingTarget CorrelationEntity entity);

    public abstract List<CorrelationDto> toDtoList(List<CorrelationEntity> entities);

    public abstract CorrelationFunctionDto toFunctionDto(CorrelationFunctionEntity entity);

    public abstract List<CorrelationFunctionDto> toFunctionDtoList(List<CorrelationFunctionEntity> entities);
}
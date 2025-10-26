package com.example.admin_back.mapper;

import com.example.admin_back.dto.*;
import com.example.admin_back.entity.RuleEntity;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", uses = {ConditionMapper.class})
public abstract class RuleMapper {

    @Mapping(target = "condition", source = "condition")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    public abstract RuleDto toDto(RuleEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "number", ignore = true)
    @Mapping(target = "condition", source = "condition")
    @Mapping(target = "isActive", source = "isActive")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    public abstract RuleEntity toEntity(RuleCreateDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "number", ignore = true)
    @Mapping(target = "condition", source = "condition")
    @Mapping(target = "isActive", source = "isActive")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    public abstract void updateEntityFromDto(RuleUpdateDto dto, @MappingTarget RuleEntity entity);

    public abstract List<RuleDto> toDtoList(List<RuleEntity> entities);
}
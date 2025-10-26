package com.example.admin_back.mapper;

import com.example.admin_back.dto.AbstractConditionDto;
import com.example.admin_back.dto.ConditionLeafDto;
import com.example.admin_back.dto.ConditionNodeDto;
import com.example.admin_back.entity.AbstractConditionEntity;
import com.example.admin_back.entity.ConditionLeafEntity;
import com.example.admin_back.entity.ConditionNodeEntity;
import org.springframework.stereotype.Component;


import java.util.stream.Collectors;

@Component
public class ConditionMapper {

    public AbstractConditionEntity toEntity(AbstractConditionDto dto) {
        if (dto == null) {
            return null;
        }
        if (dto instanceof ConditionLeafDto leafDto) {
            return toLeafEntity(leafDto);
        } else if (dto instanceof ConditionNodeDto nodeDto) {
            return toNodeEntity(nodeDto);
        } else {
            throw new IllegalArgumentException("Неизвестный тип условия: " + dto.getClass());
        }
    }

    private ConditionLeafEntity toLeafEntity(ConditionLeafDto dto) {
        ConditionLeafEntity entity = new ConditionLeafEntity();
        entity.setId(dto.getId());
        entity.setLeftOperand(dto.getLeftOperand());
        entity.setOperator(dto.getOperator());
        entity.setRightOperand(dto.getRightOperand());
        return entity;
    }

    private ConditionNodeEntity toNodeEntity(ConditionNodeDto dto) {
        ConditionNodeEntity entity = new ConditionNodeEntity();
        entity.setId(dto.getId());
        entity.setLogic(dto.getLogic());
        if (dto.getChildren() != null) {
            entity.setChildren(
                    dto.getChildren().stream()
                            .map(this::toEntity)
                            .collect(Collectors.toList())
            );
        }
        return entity;
    }

    // === Entity → DTO ===

    public AbstractConditionDto toDto(AbstractConditionEntity entity) {
        if (entity == null) {
            return null;
        }
        if (entity instanceof ConditionLeafEntity leafEntity) {
            return toLeafDto(leafEntity);
        } else if (entity instanceof ConditionNodeEntity nodeEntity) {
            return toNodeDto(nodeEntity);
        } else {
            throw new IllegalArgumentException("Неизвестный тип условия: " + entity.getClass());
        }
    }

    private ConditionLeafDto toLeafDto(ConditionLeafEntity entity) {
        ConditionLeafDto dto = new ConditionLeafDto();
        dto.setId(entity.getId());
        dto.setLeftOperand(entity.getLeftOperand());
        dto.setOperator(entity.getOperator());
        dto.setRightOperand(entity.getRightOperand());
        return dto;
    }

    private ConditionNodeDto toNodeDto(ConditionNodeEntity entity) {
        ConditionNodeDto dto = new ConditionNodeDto();
        dto.setId(entity.getId());
        dto.setLogic(entity.getLogic());
        if (entity.getChildren() != null) {
            dto.setChildren(
                    entity.getChildren().stream()
                            .map(this::toDto)
                            .collect(Collectors.toList())
            );
        }
        return dto;
    }
}
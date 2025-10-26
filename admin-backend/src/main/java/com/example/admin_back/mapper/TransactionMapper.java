package com.example.admin_back.mapper;

import com.example.admin_back.dto.TransactionDto;
import com.example.admin_back.entity.TransactionEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    TransactionDto toDto(TransactionEntity entity);

    TransactionEntity toEntity(TransactionDto dto);

    List<TransactionDto> toDtoList(List<TransactionEntity> entities);

    List<TransactionEntity> toEntityList(List<TransactionDto> dtos);
}
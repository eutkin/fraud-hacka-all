package com.example.admin_back.mapper;

import com.example.admin_back.dto.NotificationTemplateDto;
import com.example.admin_back.entity.NotificationEntity;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface NotificationMapper {

    NotificationTemplateDto toDto(NotificationEntity entity);

    NotificationEntity toEntity(NotificationTemplateDto notificationTemplateDto);
}
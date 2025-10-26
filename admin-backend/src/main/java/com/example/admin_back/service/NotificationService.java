package com.example.admin_back.service;

import com.example.admin_back.dto.NotificationChannel;
import com.example.admin_back.dto.NotificationTemplateDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationService {
    List<NotificationTemplateDto> getAll(Optional<NotificationChannel> channel);

    NotificationTemplateDto create(NotificationTemplateDto notificationTemplateDto);

    NotificationTemplateDto getById(UUID id);

    void delete(UUID id);
}

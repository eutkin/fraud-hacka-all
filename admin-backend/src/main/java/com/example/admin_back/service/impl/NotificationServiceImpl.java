package com.example.admin_back.service.impl;

import com.example.admin_back.dto.NotificationChannel;
import com.example.admin_back.dto.NotificationTemplateDto;
import com.example.admin_back.entity.NotificationEntity;
import com.example.admin_back.mapper.NotificationMapper;
import com.example.admin_back.repository.NotificationRepository;
import com.example.admin_back.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;

    @Override
    public List<NotificationTemplateDto> getAll(Optional<NotificationChannel> channel) {
        return channel.map(ch -> notificationRepository.findAllByChannel(ch).stream()
                        .map(notificationMapper::toDto)
                        .toList())
                .orElseGet(() -> notificationRepository.findAll().stream()
                        .map(notificationMapper::toDto)
                        .toList());
    }

    @Override
    public NotificationTemplateDto create(NotificationTemplateDto notificationTemplateDto) {
        NotificationEntity notificationEntity = notificationMapper.toEntity(notificationTemplateDto);
        notificationEntity.setId(UUID.randomUUID());
        return notificationMapper.toDto(notificationRepository.save(notificationEntity));

    }

    @Override
    public NotificationTemplateDto getById(UUID id) {
           return notificationRepository.findById(id).map(notificationMapper::toDto).orElseThrow(() -> new IllegalArgumentException("id not found"));
    }

    @Override
    public void delete(UUID id) {
        notificationRepository.deleteById(id);
    }
}

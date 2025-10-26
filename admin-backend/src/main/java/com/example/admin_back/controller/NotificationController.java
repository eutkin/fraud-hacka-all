package com.example.admin_back.controller;

import com.example.admin_back.dto.NotificationChannel;
import com.example.admin_back.dto.NotificationTemplateDto;
import com.example.admin_back.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
@Slf4j
@Tag(name = "Notification", description = "Модуль уведомлений")
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping("/notification")
    @Operation(summary = "Получить шаблоны уведомлений по каналу")
    public ResponseEntity<List<NotificationTemplateDto>> getAll(
            @RequestParam(value = "channel", required = false) NotificationChannel channel) {
        log.info("Get all notification templates by channel: {}", channel);
        return ResponseEntity.ok(notificationService.getAll(Optional.ofNullable(channel)));
    }

    @PostMapping("/notification")
    @Operation(summary = "Создать новый шаблон уведомления")
    public ResponseEntity<NotificationTemplateDto> create(@RequestBody NotificationTemplateDto notificationTemplateDto) {
        log.info("Create notification template with data: {}", notificationTemplateDto);
        return ResponseEntity.status(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(notificationService.create(notificationTemplateDto));
    }

    @GetMapping("/notification/{id}")
    @Operation(summary = "Получить шаблон уведомления по id")
    public ResponseEntity<NotificationTemplateDto> getById(@PathVariable UUID id) {
        log.info("Get notification template by id: {}", id);
        return ResponseEntity.ok(notificationService.getById(id));
    }

    @DeleteMapping("/notification/{id}")
    @Operation(summary = "Удалить шаблон уведомления по id")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        notificationService.delete(id);
    }

}
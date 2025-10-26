package com.example.admin_back.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class NotificationTemplateDto {
    private UUID id;
    @NotNull
    private NotificationChannel channel;
    @NotNull
    private List<String> recipients;
    @NotNull
    private String template;

}
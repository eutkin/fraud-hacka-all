package com.example.admin_back.entity;

import com.example.admin_back.dto.NotificationChannel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "notifications")
public class NotificationEntity {
    @Id
    private UUID id;
    @Column(name = "channel", nullable = false)
    @Enumerated(EnumType.STRING)
    private NotificationChannel channel;
    @Column(name = "recipients", nullable = false)
    @Convert(converter = StringListConverter.class)
    private List<String> recipients;
    @Column(name = "template", nullable = false)
    private String template;
}
